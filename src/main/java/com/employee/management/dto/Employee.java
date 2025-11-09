package com.employee.management.dto;

import java.math.BigDecimal;

import com.opencsv.bean.CsvBindByName;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Employee {
    
      @CsvBindByName(column = "Id", required = true)
      private Long id;
    
      @CsvBindByName(column = "firstName", required = true)
      private String firstName;
    
      @CsvBindByName(column = "lastName", required = true)
      private String lastName;
    
      @CsvBindByName(column = "salary", required = true)
      private BigDecimal salary;
    
      // Blank managerId should map to null
      @CsvBindByName(column = "managerId")
      private Long managerId;
    
    
}

