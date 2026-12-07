package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class SalaryServiceImpl implements SalaryService {

    private static final BigDecimal MAX_SALARY = new BigDecimal("10000.00");

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void raise(Employee employee ,BigDecimal percent){

        if (percent == null || percent.compareTo(BigDecimal.ZERO) <= 0){
            throw new InvalidRequestException(ErrorCode.EMPLOYEE_RAISE_PERCENT_INVALID);
        }

        BigDecimal increase = employee.getSalary()
                .multiply(percent)
                .divide(new BigDecimal(100) ,2 , RoundingMode.HALF_UP);

        BigDecimal newSalary = employee.getSalary().add(increase);

        if (newSalary.compareTo(MAX_SALARY) > 0){
            throw new BusinessException(ErrorCode.EMPLOYEE_SALARY_EXCEEDS_MAX);
        }

        employee.setSalary(newSalary);
    }

}
