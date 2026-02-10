package com.example.employee.service;

import com.example.employee.entity.Employee;
import com.example.employee.repository.EmployeeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmployeeService {

    private final EmployeeRepository repo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final DataFormatter formatter = new DataFormatter();

    public EmployeeService(EmployeeRepository repo) {
        this.repo = repo;
    }
    public void processExcel(MultipartFile file) {

        List<Employee> employees = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);
                if (row == null) continue;

                Employee emp = new Employee();

                emp.setName(formatter.formatCellValue(row.getCell(0)));
                emp.setPhone(formatter.formatCellValue(row.getCell(1)));
                emp.setEmail(formatter.formatCellValue(row.getCell(2)));

                Map<String, String> details = new LinkedHashMap<>();
                details.put("panNo", formatter.formatCellValue(row.getCell(3)));
                details.put("addharNo", formatter.formatCellValue(row.getCell(4)));
                details.put("uanNo", formatter.formatCellValue(row.getCell(5)));
                details.put("accountNo", formatter.formatCellValue(row.getCell(6)));

                emp.setEmployeeDetails(mapper.writeValueAsString(details));

                employees.add(emp);
            }
            repo.saveAll(employees);

        } catch (Exception e) {
            throw new RuntimeException("Failed to insert data.", e);
        }
    }
}
