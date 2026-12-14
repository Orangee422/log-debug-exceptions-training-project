package com.bootcamp.smarthome.controller;

import com.bootcamp.smarthome.device.Device;
import com.bootcamp.smarthome.exception.HomeAutomationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Central hub that manages all registered smart devices.
 *
 * Devices are stored in a fixed-size array (maximum {@value #MAX_DEVICES}).
 * The controller routes commands to devices by their ID.
 */
public class HomeController {
    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    public static final int MAX_DEVICES = 8;

    private final Device[] devices = new Device[MAX_DEVICES];
    private int deviceCount = 0;

    // -------------------------------------------------------------------------
    // Device registration
    // -------------------------------------------------------------------------

    /**
     * Registers a new device with the controller.
     * The controller accepts at most {@value #MAX_DEVICES} devices.
     *
     * @param device the device to register
     * @throws IllegalStateException if the device limit has been reached
     */
    public void addDevice(Device device) {
        if (deviceCount >= MAX_DEVICES) {
            log.error("Cannot add device: device={}, controller is at maxiumum capacity(capacity={})", device.getDeviceId(), MAX_DEVICES);
            throw new IllegalStateException();


        }
        devices[deviceCount] = device;
        deviceCount++;
        log.info("Device registered: device={} ", device);
    }

    // -------------------------------------------------------------------------
    // Device lookup
    // -------------------------------------------------------------------------

    /**
     * Finds a registered device by its ID.
     *
     * Returns {@code null} when no matching device is found.
     */
    public Device findDevice(String deviceId) {
        try{
            for (int i = 0; i <= deviceCount; i++) {
                if (devices[i] != null && devices[i].getDeviceId().equals(deviceId)) {
                    log.info("Found the required device: device={}", devices[i]);
                    return devices[i];
                }
            }
        } catch (ArrayIndexOutOfBoundsException exception){
            log.error("No device found");
            return null;
        }

        return null;
    }

    // -------------------------------------------------------------------------
    // Command routing
    // -------------------------------------------------------------------------

    /**
     * Parses {@code fullCommand}, resolves the target device, and delegates
     * execution to {@link Device#executeCommand(String)}.
     *
     * Full command format: {@code "DEVICE_ID ACTION [VALUE]"}
     * Example: {@code "LIGHT_01 SET_BRIGHTNESS 75"}
     *
     * @param fullCommand the full command string
     */
    public void sendCommand(String fullCommand) {
        String deviceId = CommandParser.extractDeviceId(fullCommand);
        String command  = CommandParser.extractCommand(fullCommand);


        Device device = findDevice(deviceId);

        try{
            checkDevice(device, deviceId);
        } catch (HomeAutomationException exception){
            log.warn("Device is null, device: device={} not found", deviceId);
            return;
        }

        try{
            checkDeviceStatus(device, deviceId);
        } catch(HomeAutomationException exception){
            log.warn("Device device={} is offline", deviceId);
            return;
        }


        finally{
            device.executeCommand(command);
        }

    }

    public void checkDevice(Device device, String deviceID) throws HomeAutomationException{
        if(device == null){
            throw new HomeAutomationException();
        }
    }

    public void checkDeviceStatus(Device device, String deviceID) throws HomeAutomationException{
        if(!device.isOnline()){
            throw new HomeAutomationException();
        }
    }

    // -------------------------------------------------------------------------
    // Utility
    // -------------------------------------------------------------------------

    /** Prints the status of every registered device. */
    public void printAllDevices() {
        log.info("Registered devices(deviceCount={}, maxDevices={})", deviceCount, MAX_DEVICES);
        for (int i = 0; i < deviceCount; i++) {
            System.out.println("  " + devices[i]);
        }

    }

    public int getDeviceCount() {
        return deviceCount;
    }
}
