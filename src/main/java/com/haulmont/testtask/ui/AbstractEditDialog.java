package com.haulmont.testtask.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.data.binder.Binder;

/**
 * Modal editor shared by all entity dialogs: a header, the form fields, and OK / Cancel.
 * Validation runs before anything reaches the database.
 *
 * <p>Subclasses build their components first and then call {@link #initForm(Binder, Component...)}
 * — the binder cannot be created in this constructor, because subclass fields do not exist yet.
 *
 * @param <T> entity being edited
 */
public abstract class AbstractEditDialog<T> extends Dialog {

    private final Button saveButton = new Button(I18n.tr("dialog.ok"));
    private final Button cancelButton = new Button(I18n.tr("dialog.cancel"));

    protected T entity;
    protected Binder<T> binder;

    protected AbstractEditDialog(String title) {
        setHeaderTitle(title);
        setModal(true);
        setResizable(false);

        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        saveButton.addClickListener(event -> save());
        cancelButton.addClickListener(event -> close());
    }

    /** Assembles the form; called from the subclass constructor once its fields exist. */
    protected final void initForm(Binder<T> fieldBinder, Component... fields) {
        this.binder = fieldBinder;
        VerticalLayout content = new VerticalLayout(fields);
        content.setPadding(false);
        content.setSpacing(true);
        add(content);
        getFooter().add(saveButton, cancelButton);
    }

    /** Opens the dialog for the given entity. */
    public void edit(T target) {
        this.entity = target;
        binder.setBean(target);
        afterBind(target);
        open();
    }

    /** Hook for fields that are not covered by the binder (references, dates). */
    protected void afterBind(T target) {
    }

    /** Writes the entity through the corresponding DAO. */
    protected abstract void persist(T entity) throws Exception;

    private void save() {
        if (!binder.validate().isOk()) {
            return;
        }
        try {
            persist(entity);
            close();
        } catch (Exception e) {
            Notification.show(I18n.tr("error.save") + " " + firstLine(e.getMessage(), e),
                    5000, Notification.Position.BOTTOM_START);
        }
    }

    private static String firstLine(String message, Exception e) {
        if (message == null || message.trim().isEmpty()) {
            return e.getClass().getSimpleName();
        }
        return message.split("\n")[0].trim();
    }
}
