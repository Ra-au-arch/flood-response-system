package com.floodresponse.citizen.data.repository;

import com.floodresponse.citizen.data.model.FloodReport;
import com.floodresponse.citizen.data.model.User;

import java.util.List;

/**
 * Legacy wrapper delegating to persistent LocalDataManager.
 */
public class DemoDataManager {

    private static DemoDataManager instance;

    private DemoDataManager() {
    }

    public static synchronized DemoDataManager getInstance() {
        if (instance == null) {
            instance = new DemoDataManager();
        }
        return instance;
    }

    public User getCurrentUser() {
        return LocalDataManager.getInstance().getCurrentUser();
    }

    public List<FloodReport> getMyReports() {
        return LocalDataManager.getInstance().getMyReports();
    }

    public FloodReport getReportById(Long id) {
        return LocalDataManager.getInstance().getReportById(id);
    }
}
