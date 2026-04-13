package com.topview.hender;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;

public class AbstractHandler implements HttpHandler {

    private Object controller;

    public AbstractHandler(Object controller){
        this.controller = controller;
    }
    @Override
    public void handle(HttpExchange exchange) throws IOException {

    }
}
