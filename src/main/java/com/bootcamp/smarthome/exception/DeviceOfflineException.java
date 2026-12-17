package com.bootcamp.smarthome.exception;

public class DeviceOfflineException extends HomeAutomationException{
    public DeviceOfflineException(String deviceID, String message){
        super(message + ' ' + deviceID);
    }
}
