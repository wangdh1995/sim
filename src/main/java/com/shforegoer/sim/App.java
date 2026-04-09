package com.shforegoer.sim;

import com.shforegoer.commons.annotation.FXScan;
import com.shforegoer.commons.config.FXPlusApplication;
import javafx.application.Application;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

@FXScan(base = {"com.shforegoer.sim.controller"})
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        ApplicationContext context = new ClassPathXmlApplicationContext("classpath:beans.xml");
        FXPlusApplication.start(App.class);
    }
}
