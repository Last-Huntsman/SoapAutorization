# 🧼 SOAP-сервис управления пользователями и ролями

## 📋 Требования
- Java 17
- Maven 3.6+

## 🚀 Сборка и запуск
```bash
mvn clean install
mvn spring-boot:run
```

Приложение будет доступно по адресу: [http://localhost:8080/ws](http://localhost:8080/ws)

---

## 📮 Примеры SOAP-запросов (PowerShell)

> Минимальные PowerShell-запросы для отправки SOAP и получения XML-ответа.

**Общие заголовки для всех запросов:**
```powershell
$headers = @{
  "Content-Type" = "text/xml; charset=utf-8"
  "SOAPAction" = ""
}
```

---

### 1. ➕ Добавление пользователя
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:addUserRequest>
         <soap:user>
            <soap:name>Ivan Ivanov</soap:name>
            <soap:login>ivan123</soap:login>
            <soap:password>Secret123</soap:password>
            <soap:roles>
               <soap:role>USER</soap:role>
               <soap:role>ANALYST</soap:role>
            </soap:roles>
         </soap:user>
      </soap:addUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

---

### 2. 🔁 Обновление пользователя
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:updateUserRequest>
         <soap:user>
            <soap:id>1</soap:id>
            <soap:name>Ivan Ivanov</soap:name>
            <soap:login>ivan123</soap:login>
            <soap:password>NewPass456</soap:password>
            <soap:roles>
               <soap:role>ADMIN</soap:role>
            </soap:roles>
         </soap:user>
      </soap:updateUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

---

### 3. 🗑️ Удаление пользователя
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:deleteUserRequest>
         <soap:id>1</soap:id>
      </soap:deleteUserRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

---

### 4. 🔍 Получение пользователя по ID
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:getUserByIdRequest>
         <soap:id>1</soap:id>
      </soap:getUserByIdRequest>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

---

### 5. 📃 Получение всех пользователей (без ролей)
```powershell
$body = @"
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://zuzukov.org/soapauthorization/soap">
   <soapenv:Header/>
   <soapenv:Body>
      <soap:getAllUsersWithoutRolesRequest/>
   </soapenv:Body>
</soapenv:Envelope>
"@

$response = Invoke-WebRequest -Uri "http://localhost:8080/ws" -Method Post -Headers $headers -Body $body
[xml]$xml = $response.Content
$xml.OuterXml -replace '><', ">`n<"
```

---

## 🛢️ Доступ к H2 Console

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:People`
- User: `sa`
- Password: *(оставить пустым)*

---

## ⚙️ Особенности реализации

- Встроенная база данных **H2 (in-memory)**
- Автоматическая инициализация схемы и данных при запуске
- Валидация:
   - обязательные поля: `name`, `login`, `password`
   - пароль должен содержать заглавную букву и цифру
- Логирование операций

---

## 🧪 Тестирование

```bash
mvn test
```

Ключевой тест: **UserAddedTest**

Проверяет:
- добавление пользователя через SOAP
- сохранение в базу данных
- корректность сохранённых данных

---

## 📂 Структура проекта (кратко)
```
src/
 ├─ main/
 │   ├─ java/org/zuzukov/soapauthorization/
 │   │   ├─ controller/
 │   │   ├─ service/
 │   │   ├─ dto/
 │   │   └─ SoapAuthorizationApplication.java
 │   └─ resources/
 │       ├─ application.yml
 │       └─ users.xsd
 └─ test/
     └─ java/...
```