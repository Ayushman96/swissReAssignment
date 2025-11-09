package com.employee.management.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.employee.management.dto.Employee;
import com.opencsv.bean.CsvToBeanBuilder;

@Service
public class CSVParsingService {

     public List<Employee> parse() throws IOException {
        ClassPathResource resource = new ClassPathResource("employees.csv");

        try (InputStream inputStream = resource.getInputStream();
             Reader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            
            return new CsvToBeanBuilder<Employee>(reader)
                    .withType(Employee.class)
                    .withIgnoreLeadingWhiteSpace(true)
                    .build()
                    .parse();
        }
    }
}
