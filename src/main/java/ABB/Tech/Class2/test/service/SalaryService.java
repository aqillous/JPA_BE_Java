package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Employee;

import java.math.BigDecimal;

public interface SalaryService {
    void raise(Employee employee , BigDecimal percent);
}
