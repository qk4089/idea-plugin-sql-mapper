# SQL Mapper Plugin

**SQL Mapper Plugin** is an IntelliJ IDEA plugin designed specifically for Mapper-based development, inspired by **MyBatisX**.  
It improves productivity by enhancing navigation, validation, and project structure awareness for Mapper classes and their corresponding XML files.

## ✨ Features

- **Bidirectional Navigation**
    - Quickly navigate between a **Mapper class** and its **corresponding XML file**.
    - Jump from **fields in a Mapper class** directly to their corresponding definitions in XML.

- **Mapper Validation**
    - Validate that Mapper **classes** and their **methods** have corresponding implementations in XML files.
    - Identify missing or mismatched mappings early in development.

- **Spring Integration**
    - Automatically registers Mapper classes as Spring Beans for navigation and search.
    - Supports Spring Boot, traditional Spring, and multi-module projects.

## ⚙️ Configuration

Configure your Mapper scan path prefix in:

```text
Settings → Other Settings → SQL Mapper
```

Specify the base package or directory prefixes to scan for Mapper classes and XML files.

## 🚀 Usage

1. Configure scan path prefixes under **Settings**.
2. Open any Mapper class or XML file.
3. Use the gutter icons or navigation actions to jump between Mapper and XML definitions.
4. Review validation results to ensure all Mapper methods are properly implemented.

## 📦 Compatibility

- IntelliJ IDEA 2024.1+
- Supports Java, Spring, Spring Boot, and multi-module Maven/Gradle projects.

## 📝 License

Apache License 2.0
