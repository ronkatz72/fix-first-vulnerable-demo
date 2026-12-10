package com.example.shop;

// DELIBERATELY VULNERABLE. Every method below contains a well-known security mistake, so that
// code scanners have something to find. Do not copy this code anywhere.

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Document;

@RestController
public class OrderController {

    private final DataSource dataSource;

    public OrderController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // SQL injection (CWE-89): the customer name is concatenated into the query.
    @GetMapping("/orders")
    public int countOrders(@RequestParam String customer) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE customer = '" + customer + "'";
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getInt(1);
        }
    }

    // Path traversal (CWE-22): "../../etc/passwd" reads any file the service can read.
    @GetMapping("/invoices")
    public byte[] invoice(@RequestParam String name) throws IOException {
        File file = new File("/var/shop/invoices/" + name);
        return Files.readAllBytes(file.toPath());
    }

    // XML external entities (CWE-611): the parser resolves DOCTYPE declarations.
    @PostMapping("/orders/import")
    public String importOrder(@RequestBody InputStream xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(xml);
        return document.getDocumentElement().getAttribute("id");
    }

    // Weak hash (CWE-328): MD5 for passwords.
    static byte[] hashPassword(String password) throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("MD5").digest(password.getBytes());
    }
}
