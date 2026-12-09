package com.grandhaven.filter;

import com.grandhaven.util.DbContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Closes the shared database pool when the web application stops or is redeployed, so SQL Server does not keep
 * orphan sessions holding locks (they made later logins fail with "Lock request time out period exceeded").
 *
 * <p>Layer: Filter / Listener
 * <p>Module: 1
 * <p>UC: Không có
 * <p>BR: Không có
 *
 * @author The Grand Haven Team
 */
@WebListener
public class DbPoolShutdownListener implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        DbContext.shutdown();
    }
}
