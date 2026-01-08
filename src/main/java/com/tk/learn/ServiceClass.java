package com.tk.learn;

import jakarta.inject.Singleton;

@Singleton
public class ServiceClass {

    public String getServiceMessage(){
        return "Hello World from ServiceClass";
    }
}
