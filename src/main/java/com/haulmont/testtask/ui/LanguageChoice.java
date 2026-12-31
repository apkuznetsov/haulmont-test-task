package com.haulmont.testtask.ui;

import java.io.Serializable;
import java.util.Locale;

/**
 * Session attribute remembering an explicit language choice (navbar switch), so the selection
 * survives the reload that applies it.
 */
public final class LanguageChoice implements Serializable {

    private static final long serialVersionUID = 1L;

    public final Locale locale;

    public LanguageChoice(Locale locale) {
        this.locale = locale;
    }
}
