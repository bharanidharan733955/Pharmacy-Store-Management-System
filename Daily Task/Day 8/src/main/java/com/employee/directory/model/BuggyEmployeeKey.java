package com.employee.directory.model;

import java.util.Objects;

public class BuggyEmployeeKey {

    private final int employeeId;
    private final String departmentCode;

    public BuggyEmployeeKey(int employeeId, String departmentCode) {
        this.employeeId = employeeId;
        this.departmentCode = departmentCode != null ? departmentCode.trim().toUpperCase() : "";
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BuggyEmployeeKey that = (BuggyEmployeeKey) o;
        return employeeId == that.employeeId && Objects.equals(departmentCode, that.departmentCode);
    }

    @Override
    public String toString() {
        return String.format("BuggyEmployeeKey[id=%d, dept='%s', identityHash=%d]",
                employeeId, departmentCode, System.identityHashCode(this));
    }
}
