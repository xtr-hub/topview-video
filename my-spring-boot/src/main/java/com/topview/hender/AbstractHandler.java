package com.topview.hender;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.topview.model.AbstractController;

import java.io.IOException;

public class AbstractHandler implements HttpHandler {

    private AbstractController controller;

    public AbstractHandler(AbstractController controller){
        this.controller = controller;
    }
    @Override
    public void handle(HttpExchange exchange) throws IOException {

    }
}
