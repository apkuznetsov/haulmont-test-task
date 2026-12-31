package com.haulmont.testtask.pharmacydb;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Shuts the embedded database down when the web application is stopped, so that the file
 * database is flushed and no lock file is left behind. Registered in WEB-INF/web.xml:
 * the deployment descriptor of this project is version 2.5, so annotation scanning for
 * {@code @WebListener} is not available.
 */
public class PharmacyRepositoryListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        PharmacyRepository.getInstance();
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        PharmacyRepository.getInstance().shutdown();
    }
}
