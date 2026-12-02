package com.employee.directory.service;

import com.employee.directory.model.DepartmentAnalytics;
import com.employee.directory.model.Employee;

import java.util.*;

public class EmployeeDirectoryService {

    private final Map<Integer, Employee> directory = new HashMap<>();

    public static final Comparator<Employee> TOP_SALARY_COMPARATOR_CHAIN = Comparator
            .comparingDouble(Employee::getSalary).reversed()
            .thenComparing(Employee::getName)
            .thenComparing(Employee::getDepartment)
            .thenComparingInt(Employee::getId);

    public boolean addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Cannot add null employee");
        }
        if (directory.containsKey(employee.getId())) {
            return false;
        }
        directory.put(employee.getId(), employee);
        return true;
    }

    public Optional<Employee> findById(int id) {
        return Optional.ofNullable(directory.get(id));
    }

    public boolean containsEmployee(int id) {
        return directory.containsKey(id);
    }

    public Optional<Employee> removeEmployee(int id) {
        return Optional.ofNullable(directory.remove(id));
    }

    public boolean updateSalary(int id, double newSalary) {
        Employee emp = directory.get(id);
        if (emp != null) {
            emp.setSalary(newSalary);
            return true;
        }
        return false;
    }

    public int size() {
        return directory.size();
    }

    public Collection<Employee> getAllEmployees() {
        return Collections.unmodifiableCollection(directory.values());
    }

    public void clear() {
        directory.clear();
    }

    public Map<String, Integer> countByDepartmentUsingMerge() {
        Map<String, Integer> departmentCounts = new HashMap<>();
        for (Employee emp : directory.values()) {
            departmentCounts.merge(emp.getDepartment(), 1, Integer::sum);
        }
        return departmentCounts;
    }

    public Map<String, Integer> countByRoleUsingMerge() {
        Map<String, Integer> roleCounts = new HashMap<>();
        for (Employee emp : directory.values()) {
            roleCounts.merge(emp.getRole(), 1, Integer::sum);
        }
        return roleCounts;
    }

    public Map<String, Double> aggregatePayrollByDepartmentUsingMerge() {
        Map<String, Double> departmentPayroll = new HashMap<>();
        for (Employee emp : directory.values()) {
            departmentPayroll.merge(emp.getDepartment(), emp.getSalary(), Double::sum);
        }
        return departmentPayroll;
    }

    public Map<String, Integer> countByDepartmentOldWay() {
        Map<String, Integer> departmentCounts = new HashMap<>();
        for (Employee emp : directory.values()) {
            String dept = emp.getDepartment();
            if (!departmentCounts.containsKey(dept)) {
                departmentCounts.put(dept, 1);
            } else {
                departmentCounts.put(dept, departmentCounts.get(dept) + 1);
            }
        }
        return departmentCounts;
    }

    public NavigableMap<String, DepartmentAnalytics> generateDepartmentReport() {
        NavigableMap<String, DepartmentAnalytics> report = new TreeMap<>();

        for (Employee emp : directory.values()) {

            report.computeIfAbsent(emp.getDepartment(), DepartmentAnalytics::new)
                  .addEmployee(emp);
        }

        return report;
    }

    public Optional<String> getFirstDepartmentName() {
        NavigableMap<String, DepartmentAnalytics> report = generateDepartmentReport();
        return report.isEmpty() ? Optional.empty() : Optional.of(report.firstKey());
    }

    public Optional<String> getLastDepartmentName() {
        NavigableMap<String, DepartmentAnalytics> report = generateDepartmentReport();
        return report.isEmpty() ? Optional.empty() : Optional.of(report.lastKey());
    }

    public NavigableMap<String, DepartmentAnalytics> getDepartmentSubRange(
            String fromDept, boolean fromInclusive,
            String toDept, boolean toInclusive) {
        NavigableMap<String, DepartmentAnalytics> report = generateDepartmentReport();
        return report.subMap(fromDept, fromInclusive, toDept, toInclusive);
    }

    public List<Employee> getEmployeesSortedByIdNatural() {
        List<Employee> list = new ArrayList<>(directory.values());
        Collections.sort(list);
        return list;
    }

    public TreeSet<Employee> getEmployeeTreeSet() {
        return new TreeSet<>(directory.values());
    }

    public int binarySearchById(List<Employee> sortedList, int targetId) {

        Employee probe = new Employee(targetId, "Probe", "Dept", "Role", 0.0, 0);
        return Collections.binarySearch(sortedList, probe);
    }

    public List<Employee> getTopEarners(int limit) {
        if (limit <= 0) return Collections.emptyList();

        return directory.values().stream()
                .sorted(TOP_SALARY_COMPARATOR_CHAIN)
                .limit(limit)
                .toList();
    }

    public List<Employee> getTopEarnersUsingPriorityQueue(int limit) {
        if (limit <= 0) return Collections.emptyList();

        Comparator<Employee> minHeapComparator = TOP_SALARY_COMPARATOR_CHAIN.reversed();
        PriorityQueue<Employee> minHeap = new PriorityQueue<>(limit, minHeapComparator);

        for (Employee emp : directory.values()) {
            if (minHeap.size() < limit) {
                minHeap.offer(emp);
            } else if (TOP_SALARY_COMPARATOR_CHAIN.compare(emp, minHeap.peek()) < 0) {

                minHeap.poll();
                minHeap.offer(emp);
            }
        }

        List<Employee> result = new ArrayList<>(minHeap);
        result.sort(TOP_SALARY_COMPARATOR_CHAIN);
        return result;
    }
}
