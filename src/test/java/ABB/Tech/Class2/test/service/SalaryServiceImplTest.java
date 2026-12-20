package ABB.Tech.Class2.test.service;

import ABB.Tech.Class2.test.entity.Employee;
import ABB.Tech.Class2.test.enums.ErrorCode;
import ABB.Tech.Class2.test.exception.BusinessException;
import ABB.Tech.Class2.test.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SalaryServiceImplTest {

    private final SalaryServiceImpl service = new SalaryServiceImpl();

    private Employee employee(String salary) {
        Employee e = new Employee();
        e.setSalary(new BigDecimal(salary));
        return e;
    }

    @Test
    void raise_appliesPercentage() {
        Employee e = employee("1000.00");
        service.raise(e, new BigDecimal("10"));
        assertThat(e.getSalary()).isEqualByComparingTo("1100.00");
    }

    @Test
    void raise_roundsHalfUpToTwoDecimals() {
        Employee e = employee("333.33");
        service.raise(e, new BigDecimal("1"));       // 3.3333 -> 3.33
        assertThat(e.getSalary()).isEqualByComparingTo("336.66");
    }

    @Test
    void raise_reachingExactlyMaxSalary_isAllowed() {
        Employee e = employee("8000.00");
        service.raise(e, new BigDecimal("25"));
        assertThat(e.getSalary()).isEqualByComparingTo("10000.00");
    }

    @Test
    void raise_aboveMax_throwsAndKeepsSalary() {
        Employee e = employee("9500.00");
        assertThatThrownBy(() -> service.raise(e, new BigDecimal("10")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_SALARY_EXCEEDS_MAX);
        assertThat(e.getSalary()).isEqualByComparingTo("9500.00");
    }

    @Test
    void raise_nullZeroOrNegativePercent_throwsInvalidRequest() {
        Employee e = employee("1000.00");
        for (BigDecimal bad : new BigDecimal[]{null, BigDecimal.ZERO, new BigDecimal("-5")}) {
            assertThatThrownBy(() -> service.raise(e, bad))
                    .isInstanceOf(InvalidRequestException.class)
                    .extracting("errorCode").isEqualTo(ErrorCode.EMPLOYEE_RAISE_PERCENT_INVALID);
        }
        assertThat(e.getSalary()).isEqualByComparingTo("1000.00");
    }
}