package com.qin.switch705.service;

public interface QrDeviceDataService {
    void processDeviceData(String jsonPayload);
    void exportToExcel();
}
