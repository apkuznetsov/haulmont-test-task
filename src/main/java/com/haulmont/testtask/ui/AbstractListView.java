package com.haulmont.testtask.ui;

import com.haulmont.testtask.dao.ThrowingAction;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

import java.util.List;

/**
 * Common frame for the four entity screens: title, lazy search field, optional extra filter
 * controls, grid and the add / edit / delete toolbar. Subclasses describe columns, data loading
 * and row actions, and call {@link #refresh()} as the last step of their constructor.
 *
 * @param <T> entity type shown in the grid
 */
public abstract class AbstractListView<T> extends VerticalLayout {

    protected final Grid<T> grid = new Grid<>();
    protected final TextField filterField = new TextField();

    /** Filter row: search field, extra filter controls and the action buttons. */
    protected final HorizontalLayout toolbar = new HorizontalLayout();

    private final Button addButton = new Button(I18n.tr("action.add"), VaadinIcon.PLUS.create());
    private final Button editButton = new Button(I18n.tr("action.edit"));
    private final Button deleteButton = new Button(I18n.tr("action.delete"));

    protected AbstractListView(String title) {
        setSizeFull();
        setPadding(false);
        setSpacing(false);

        grid.setWidthFull();
        grid.addThemeVariants(GridVariant.LUMO_NO_BORDER);
        grid.setColumnReorderingAllowed(true);
        addColumns(grid);

        filterField.setPlaceholder(searchPlaceholder());
        filterField.setValueChangeMode(ValueChangeMode.LAZY);
        filterField.setValueChangeTimeout(300);
        filterField.addValueChangeListener(event -> refresh());

        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        editButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
        addButton.addClickListener(event -> create());
        editButton.addClickListener(event -> edit(grid.getSelectedItems().iterator().next()));
        deleteButton.addClickListener(event -> {
            T selected = grid.getSelectedItems().iterator().next();
            run(() -> delete(selected));
        });
        setActionsEnabled(false);

        grid.asSingleSelect().addValueChangeListener(event ->
                setActionsEnabled(event.getValue() != null));

        toolbar.add(filterField, new HorizontalLayout(addButton, editButton, deleteButton));
        add(new H2(title), toolbar, grid);
    }

    /**
     * Adds an extra filter control between the search field and the action buttons.
     * Call it from the subclass constructor — not before {@code super()}, because subclass
     * fields (and the DAOs behind the control) do not exist while the base constructor runs.
     */
    protected final void addFilterControl(Component control) {
        toolbar.addComponentAtIndex(toolbar.getComponentCount() - 1, control);
    }

    /** Adds the columns of this entity to the grid. */
    protected abstract void addColumns(Grid<T> grid);

    /** Placeholder of the search field. */
    protected abstract String searchPlaceholder();

    /** Reads the rows matching the current filter value. */
    protected abstract List<T> fetch(String filterValue) throws Exception;

    /** Opens a dialog for a new entity. */
    protected abstract void create();

    /** Opens a dialog for an existing entity. */
    protected abstract void edit(T entity);

    /** Removes the entity from the database. */
    protected abstract void delete(T entity) throws Exception;

    /**
     * Reloads the grid with the current filter. Subclasses must call it once at the end of the
     * constructor: calling it from the base constructor would run {@link #fetch(String)} before
     * the subclass DAO fields are assigned.
     */
    protected final void refresh() {
        run(() -> grid.setItems(fetch(filterField.getValue())));
    }

    /**
     * Runs a database operation, reporting failures as a user readable notification
     * instead of leaking a stack trace to the console only.
     */
    protected final void run(ThrowingAction action) {
        try {
            action.run();
        } catch (Exception e) {
            Notification.show(messageFor(e), 5000, Notification.Position.BOTTOM_START);
            e.printStackTrace();
        }
    }

    private void setActionsEnabled(boolean enabled) {
        editButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
    }

    private static String messageFor(Exception e) {
        String text = e.getMessage();
        if (text == null || text.trim().isEmpty()) {
            return e.getClass().getSimpleName();
        }
        return text.split("\n")[0].trim();
    }
}
