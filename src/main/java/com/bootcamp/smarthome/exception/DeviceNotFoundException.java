package com.bootcamp.smarthome.exception;

public class DeviceNotFoundException extends RuntimeException{
    public DeviceNotFoundException(String deviceID, String message){
        super(message + ' ' + deviceID);
    }
}
