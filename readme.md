# Phần 1

## Vai trò

Bạn là một **Kiến trúc sư phần mềm Java (Java Software Architect)** và **Senior Java Engineer** giàu kinh nghiệm.

---

## Bối cảnh

Hiện tại chúng ta có một lớp Java cũ (`OrderFulfillmentService`) chịu trách nhiệm xử lý các sản phẩm trong đơn hàng.

Đối với mỗi loại sản phẩm, hệ thống sẽ thực hiện những nghiệp vụ khác nhau, ví dụ:

* Cấp quyền truy cập khóa học
* Tạo nhãn vận chuyển
* Đặt dịch vụ giao hàng
* Đóng gói hàng dễ vỡ
* ...

Tuy nhiên, mỗi khi xuất hiện một loại sản phẩm mới (ví dụ: `VOUCHER`, `E_WALLET`), lập trình viên buộc phải sửa trực tiếp logic trong phương thức `processOrder`.

Điều này vi phạm:

* **Open-Closed Principle (OCP)**: Mỗi lần mở rộng đều phải sửa mã nguồn cũ.
* **Single Responsibility Principle (SRP)**: Một lớp phải chịu quá nhiều trách nhiệm.

---

## Mã nguồn hiện tại (Legacy Code)

```java
public class OrderFulfillmentService {
    public FulfillmentResult processOrder(Order order, User customer) {
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new RuntimeException("Order is not paid yet");
        }

        for (OrderItem item : order.getItems()) {
            String type = item.getProductType();

            if (type.equals("DIGITAL_COURSE")) {
                System.out.println("Granting access to course ID: " + item.getProductId());
                System.out.println("Sending email with login credentials to " + customer.getEmail());
            }
            else if (type.equals("PHYSICAL_STANDARD")) {
                System.out.println("Generating shipping label for standard delivery...");
                System.out.println("Deducting inventory in warehouse for item: " + item.getProductId());
            }
            else if (type.equals("PHYSICAL_FRAGILE")) {
                System.out.println("Applying special bubble wrap packaging...");
                System.out.println("Booking specialized fragile courier for item: " + item.getProductId());
                System.out.println("Adding extra shipping insurance...");
            }
            else {
                throw new RuntimeException("Product type not supported for fulfillment");
            }
        }

        order.setStatus("FULFILLED");
        return new FulfillmentResult(order.getId(), "SUCCESS");
    }
}
```

---

# Mục tiêu & Yêu cầu

## 1. Áp dụng Design Pattern

Triển khai **Strategy Pattern** kết hợp với **Factory Pattern** (đóng vai trò như một Registry) để tách biệt từng nghiệp vụ xử lý (fulfillment) khỏi lớp điều phối (`OrderFulfillmentService`).

---

## 2. Tuân thủ Open-Closed Principle (OCP)

Việc bổ sung một loại sản phẩm mới **không được yêu cầu chỉnh sửa**:

* `OrderFulfillmentService`
* bất kỳ Strategy hiện có nào

Chỉ cần thêm Strategy mới và cập nhật enum.

---

## 3. Đảm bảo Type Safety

Không sử dụng `String` để xác định loại sản phẩm.

Thay vào đó, sử dụng enum `ProductType` nhằm:

* tránh lỗi gõ sai chuỗi (typo),
* hỗ trợ kiểm tra kiểu dữ liệu tại thời điểm biên dịch (compile-time),
* giúp IDE hỗ trợ tốt hơn.

---

## 4. Tối ưu hiệu năng (Tra cứu O(1))

Không được:

* duyệt `List`
* sử dụng `stream().filter()`
* tìm Strategy theo kiểu tuyến tính (linear search)

Factory phải:

* khởi tạo duy nhất một lần,
* xây dựng và lưu toàn bộ Strategy trong một `EnumMap<ProductType, FulfillmentStrategy>`,
* lấy Strategy bằng:

```java
map.get(productType)
```

với độ phức tạp:

```
O(1)
```

---

## 5. Kiểm tra trùng lặp ngay khi khởi tạo (Fail-Fast)

Trong quá trình khởi tạo Factory:

Nếu có nhiều Strategy cùng khai báo xử lý một `ProductType`, hệ thống phải ném:

```java
IllegalStateException
```

để phát hiện lỗi cấu hình càng sớm càng tốt.

---

## 6. Tuân thủ Clean Code & SOLID

### Single Responsibility Principle (SRP)

Mỗi Strategy chỉ chịu trách nhiệm xử lý **duy nhất một** loại sản phẩm.

---

### Liskov Substitution Principle (LSP)

Mọi Strategy đều phải có thể thay thế lẫn nhau thông qua interface chung mà không làm thay đổi hành vi của hệ thống.

---

### Dependency Injection

Áp dụng **Constructor Injection**, tương thích với cơ chế Dependency Injection chuẩn của Spring Boot.

---

# Kết quả cần cung cấp (Deliverables)

## 1. ProductType.java

Khai báo enum chứa toàn bộ các loại sản phẩm:

* DIGITAL_COURSE
* PHYSICAL_STANDARD
* PHYSICAL_FRAGILE
* VOUCHER
* E_WALLET

---

## 2. FulfillmentStrategy.java

Định nghĩa interface bao gồm hai phương thức:

```java
ProductType getProductType();

void fulfill(OrderItem item, User customer);
```

---

## 3. Các lớp Strategy

Triển khai riêng biệt cho từng loại sản phẩm, ví dụ:

* DigitalCourseFulfillmentStrategy
* PhysicalStandardFulfillmentStrategy
* PhysicalFragileFulfillmentStrategy
* VoucherFulfillmentStrategy
* EWalletFulfillmentStrategy

Mỗi lớp chỉ xử lý đúng một nghiệp vụ.

---

## 4. FulfillmentStrategyFactory.java

Triển khai Factory có nhiệm vụ:

* khởi tạo `EnumMap`,
* đăng ký toàn bộ Strategy,
* phát hiện Strategy bị trùng,
* cung cấp Strategy tương ứng trong thời gian O(1).

---

## 5. OrderFulfillmentService.java

Refactor lớp Service để:

* nhận Factory thông qua Constructor Injection,
* điều phối quy trình xử lý đơn hàng,
* không còn chứa các câu lệnh `if-else` hoặc `switch-case` theo loại sản phẩm.

---

## 6. Domain Stubs

Xây dựng các lớp mô phỏng (có thể biên dịch được) bao gồm:

* Order
* OrderItem
* User
* PaymentStatus
* FulfillmentResult

---

# Tổng quan kiến trúc sau khi tái cấu trúc

## 1. Sơ đồ kiến trúc

```
                 OrderFulfillmentService
                      (Orchestrator)
                            │
                            ▼
                 FulfillmentStrategyFactory
                         (Registry)
                            │
                  EnumMap<ProductType, Strategy>
                            │
        ┌───────────────────┼────────────────────┐
        │                   │                    │
        ▼                   ▼                    ▼
DigitalCourse      PhysicalStandard     PhysicalFragile
    Strategy            Strategy              Strategy
        │
        ├───────────────► VoucherStrategy
        │
        └───────────────► EWalletStrategy
```

---

# Phân tích độ phức tạp

| Tiêu chí                    | Trước khi tối ưu               | Sau khi tối ưu | Giải thích                                                                                      |
| --------------------------- | ------------------------------ | -------------- | ----------------------------------------------------------------------------------------------- |
| **Thời gian chọn Strategy** | O(N) (if-else hoặc duyệt List) | O(1)           | Tra cứu trực tiếp bằng `EnumMap`.                                                               |
| **Độ phức tạp bộ nhớ**      | O(1)                           | O(N)           | Chỉ tốn thêm một lượng nhỏ bộ nhớ để lưu Map tham chiếu tới các Strategy.                       |
| **Rủi ro khi bảo trì**      | Cao                            | Gần như bằng 0 | Khi thêm loại sản phẩm mới, chỉ cần thêm enum và Strategy mới, không phải sửa mã nguồn hiện có. |

---

## Sửa lỗi Phần 1: Thiếu annotation Spring Bean để tự động quét cấu hình (Component Scanning)

### Lỗi phát sinh
Nếu không khai báo các Annotation của Spring Boot như `@Component` trên các Strategy và Factory, hoặc `@Service` trên `OrderFulfillmentService`, cơ chế Dependency Injection của Spring Boot (Component Scan) sẽ không thể tự động phát hiện và đăng ký chúng thành các Bean. Điều này dẫn tới việc tự động Autowire các Dependency (ví dụ: inject danh sách `List<FulfillmentStrategy>` vào Factory) sẽ thất bại hoàn toàn khi khởi chạy dự án thực tế.

### Prompt khắc phục lỗi
Dưới đây là prompt bổ sung để hướng dẫn AI khắc phục lỗi này:

```text
Hãy cập nhật các lớp Java trong package `fulfillment` (bao gồm OrderFulfillmentService, FulfillmentStrategyFactory và các Strategy cụ thể như DigitalCourseFulfillmentStrategy, PhysicalStandardFulfillmentStrategy, v.v.) để đảm bảo chúng tương thích hoàn toàn với cơ chế Component Scanning của Spring Boot:
1. Thêm Annotation `@Service` (từ gói `org.springframework.stereotype.Service`) cho `OrderFulfillmentService`.
2. Thêm Annotation `@Component` (từ gói `org.springframework.stereotype.Component`) cho `FulfillmentStrategyFactory` và tất cả các lớp Strategy cụ thể triển khai từ `FulfillmentStrategy`.
3. Đảm bảo cấu trúc code vẫn có thể tự khởi tạo thủ công (ví dụ trong các lớp Unit Test hoặc hàm main test) mà không bị phụ thuộc cứng vào Spring context.
```

---

## Sửa lỗi Phần 1 (Tiếp theo): Lỗi NullPointerException (NPE) khi tra cứu với ProductType bằng null trên EnumMap

### Lỗi phát sinh
Lớp `FulfillmentStrategyFactory` sử dụng cấu trúc dữ liệu `EnumMap` để tối ưu hóa việc lưu trữ và tra cứu Strategy theo `ProductType`. Tuy nhiên, theo đặc tả của Java, `EnumMap` **không cho phép các khóa (key) có giá trị null**. Nếu gọi `strategyMap.get(productType)` với `productType` là `null`, JVM sẽ ném ngay lập tức một lỗi `NullPointerException` (NPE). Lỗi này thường xảy ra khi một mặt hàng (`OrderItem`) trong đơn hàng chưa được thiết lập loại sản phẩm hoặc loại sản phẩm bị lỗi dữ liệu đầu vào.

### Prompt khắc phục lỗi
Dưới đây là prompt bổ sung để hướng dẫn AI khắc phục lỗi này:

```text
Hãy tối ưu hóa phương thức `getStrategy(ProductType productType)` và constructor của lớp `FulfillmentStrategyFactory` để phòng tránh các lỗi liên quan đến giá trị null:
1. Trong phương thức `getStrategy(ProductType productType)`, thực hiện kiểm tra kiểm soát lỗi sớm (fail-fast): Nếu `productType` nhận giá trị null, ném ngay ngoại lệ `IllegalArgumentException("Product type cannot be null")` thay vì để `EnumMap` ném ra `NullPointerException`.
2. Trong constructor `FulfillmentStrategyFactory(List<FulfillmentStrategy> strategies)`, thêm kiểm tra điều kiện an toàn: Bỏ qua các phần tử null trong danh sách `strategies` nếu có, và đảm bảo danh sách không bị lỗi `NullPointerException` khi duyệt qua (ví dụ: kiểm tra null cho tham số `strategies`).
```

---

# Phần 2

## Vai trò

Bạn là một **Kiến trúc sư phần mềm Java (Java Software Architect)** và **Senior Java Backend Engineer** có kinh nghiệm xây dựng ứng dụng microservices và monolith quy mô lớn trên nền tảng Spring Boot.

---

## Bối cảnh

Chúng ta đang phát triển một ứng dụng web monolithic sử dụng:
* **Spring Boot 3.x**
* **Spring MVC / Spring Data JPA / Hibernate**
* **MySQL** làm hệ quản trị cơ sở dữ liệu.

Trong cơ sở dữ liệu, bảng `user` có hai ràng buộc duy nhất (UNIQUE constraints):
* `email` (`uk_user_email`)
* `username` (`uk_user_username`)

Khi người dùng đăng ký tài khoản mới bằng một email hoặc username đã tồn tại, hệ thống ném ra lỗi vi phạm ràng buộc dữ liệu:
```text
org.springframework.dao.DataIntegrityViolationException
  └─ caused by org.hibernate.exception.ConstraintViolationException
       └─ caused by java.sql.SQLIntegrityConstraintViolationException: Duplicate entry '...' for key 'uk_user_email'
```

---

## Vấn đề hiện tại

Hiện tại, exception này chưa được xử lý ở tầng ứng dụng dẫn tới:
1. Server trả về HTTP Status **500 Internal Server Error**.
2. Chi tiết stack trace lỗi bị phơi bày hoàn toàn ở client.
3. Lộ thông tin cấu trúc cơ sở dữ liệu và tên ràng buộc (`uk_user_email`, `uk_user_username`), tạo ra lỗ hổng bảo mật nghiêm trọng.
4. Trải nghiệm người dùng kém (không hiển thị thông báo lỗi thân thiện trực quan như *"Email đã được sử dụng"*).

Lập trình viên trong dự án có xu hướng lạm dụng các khối `try-catch` lặp đi lặp lại ở mọi Service để bắt lỗi này, gây ô nhiễm mã nguồn và vi phạm nguyên tắc DRY (Don't Repeat Yourself) cùng Separation of Concerns (SoC).

---

## Mục tiêu & Yêu cầu thiết kế

Hãy đưa ra giải pháp toàn diện và chuẩn mực nhất để xử lý ngoại lệ `DataIntegrityViolationException` phát sinh từ JPA/Hibernate trong Spring Boot 3.x, đáp ứng các tiêu chuẩn sau:

### 1. Phân tích nguyên nhân và Chuỗi ngoại lệ (Exception Wrapping)
* Giải thích cơ chế ánh xạ ngoại lệ từ Database Driver (`SQLIntegrityConstraintViolationException`) qua ORM (`ConstraintViolationException` của Hibernate) tới Persistence Exception Translation của Spring (`DataIntegrityViolationException`).

### 2. Thiết kế Cơ chế Xử lý Tập trung (Global Exception Handling)
* Sử dụng `@RestControllerAdvice` và `@ExceptionHandler` để bắt các ngoại lệ một cách tập trung tại tầng Controller.
* **Tuyệt đối cấm** viết code `try-catch` xử lý `DataIntegrityViolationException` thủ công ở các lớp Service.

### 3. Thiết kế Business Exceptions riêng biệt
* Tạo các ngoại lệ nghiệp vụ cụ thể:
  * `EmailAlreadyExistsException`
  * `UsernameAlreadyExistsException`
* Kế thừa từ `RuntimeException` để tách biệt các ngoại lệ nghiệp vụ ra khỏi các lỗi cơ sở dữ liệu thô.

### 4. Sử dụng Aspect-Oriented Programming (AOP) để Logging tập trung
* Aspect chỉ đóng vai trò ghi log (Cross-cutting concern), không can thiệp vào logic xử lý nghiệp vụ hoặc sửa đổi dữ liệu trả về của API.
* Xây dựng một Aspect (`ExceptionLoggingAspect`) dùng `@AfterThrowing` chỉ để ghi lại nhật ký lỗi (logging) phát sinh từ các Service.

### 5. Phân tích chi tiết lỗi (Parsing Constraint Name)
* Tại Global Exception Handler, viết logic trích xuất thông tin lỗi gốc bằng cách sử dụng `NestedExceptionUtils.getMostSpecificCause(ex)`.
* Phân tích thông điệp lỗi gốc (ví dụ: chứa chuỗi `uk_user_email` hoặc `uk_user_username`) để ném ra đúng exception nghiệp vụ tương ứng (`EmailAlreadyExistsException` hoặc `UsernameAlreadyExistsException`).

### 6. Chuẩn hóa Định dạng Phản hồi (API Error Response Blueprint)
* Thiết kế đối tượng phản hồi lỗi JSON nhất quán (ví dụ: `ApiErrorResponse` sử dụng Record) chứa đầy đủ thông tin:
  * `timestamp` (thời gian lỗi)
  * `status` (mã HTTP - sử dụng **HTTP 409 Conflict**)
  * `error` (tên mã lỗi HTTP ngắn gọn)
  * `message` (thông điệp lỗi bằng tiếng Việt thân thiện, không lộ constraint DB)
  * `path` (URI của API gây lỗi)
* Giải thích rõ khi nào nên dùng **409 Conflict** (xung đột dữ liệu) thay vì **400 Bad Request** (lỗi tham số đầu vào).

### 7. Phân tích Best Practice & So sánh
* Đưa ra bảng so sánh chi tiết giữa việc dùng **Try-Catch thủ công tại Service** và **Global Exception Handler tập trung** dựa trên các tiêu chí SOLID, DRY, Security, Reusability, Testability.
* Phân tích phương án phòng ngừa: Có nên gọi `existsByEmail()` trước khi lưu dữ liệu hay không? Làm sao giải quyết triệt để vấn đề **Race Condition** khi 2 yêu cầu đăng ký cùng email đến đồng thời?

### 8. Kết quả cần cung cấp (Deliverables)
* Mã nguồn hoàn chỉnh cho các file:
  * `EmailAlreadyExistsException.java` & `UsernameAlreadyExistsException.java`
  * `ExceptionLoggingAspect.java`
  * `GlobalExceptionHandler.java` (bao gồm xử lý `DataIntegrityViolationException` và các exception nghiệp vụ)
  * `ApiErrorResponse.java` (định dạng trả về client)
* Sơ đồ luồng xử lý ngoại lệ bằng ký tự ASCII hoặc Mermaid.

---

## Sửa lỗi Phần 2: Đệ quy ném ngoại lệ trong GlobalExceptionHandler

### Lỗi phát sinh
Trong thiết kế ban đầu của `GlobalExceptionHandler`, phương thức xử lý `DataIntegrityViolationException` thực hiện việc ném (`throw`) các ngoại lệ nghiệp vụ như `EmailAlreadyExistsException` hoặc `UsernameAlreadyExistsException`.
Tuy nhiên, trong vòng đời xử lý ngoại lệ của Spring MVC (`ExceptionHandlerExceptionResolver`), khi một phương thức `@ExceptionHandler` ném ra một ngoại lệ mới, Spring **không** tự động quay vòng lại để tìm kiếm một phương thức xử lý khác cho ngoại lệ mới này trong cùng một lượt xử lý. Thay vào đó, ngoại lệ mới sẽ bị ném thẳng ra ngoài (bubble up), dẫn đến việc client nhận lỗi HTTP 500 kèm theo stack trace thay vì mã lỗi HTTP 409 Conflict được định nghĩa ở các handler tương ứng.

### Prompt khắc phục lỗi
Dưới đây là prompt bổ sung để hướng dẫn AI khắc phục lỗi đệ quy này:

```text
Hãy tối ưu lại phương thức `handleConstraintViolation` trong lớp `GlobalExceptionHandler` để tránh lỗi đệ quy/lan truyền ngoại lệ khi ném trực tiếp các Exception nghiệp vụ bên trong `@ExceptionHandler`:
1. Thay vì ném `throw new EmailAlreadyExistsException()` hoặc `throw new UsernameAlreadyExistsException()`, hãy gọi trực tiếp phương thức xử lý tương ứng (`handleEmailAlreadyExists` hoặc `handleUsernameAlreadyExists`) và trả về đối tượng `ResponseEntity<ApiErrorResponse>` trực tiếp.
2. Trả về kết quả fallback hợp lý (ví dụ: HTTP 409 Conflict với thông báo lỗi chung) nếu thông điệp lỗi gốc không chứa các ràng buộc khoá trùng lặp đã biết.
3. Đảm bảo toàn bộ quy trình xử lý không phát sinh ngoại lệ mới trong quá trình ánh xạ phản hồi lỗi.
```

---

# Phần 3

## Nhiệm vụ 1

## Role

Bạn là một **Senior System Analyst**, **Solution Architect** và **Senior Java Software Architect** với hơn 15 năm kinh nghiệm thiết kế các hệ thống giáo dục, LMS, Booking Platform và Enterprise Application.

Nhiệm vụ của bạn là phân tích yêu cầu nghiệp vụ, yêu cầu phi chức năng (Non-functional Requirements), từ đó đề xuất một **Tech Stack hoàn chỉnh** cho dự án.

Không chỉ liệt kê công nghệ, bạn phải giải thích rõ:

* Vì sao lựa chọn công nghệ đó.
* Công nghệ đó giải quyết vấn đề gì.
* Trade-off của từng lựa chọn.
* Vì sao không chọn các công nghệ thay thế.
* Đánh giá mức độ phù hợp với hệ thống hiện tại và khả năng mở rộng trong tương lai.

---

# Bối cảnh dự án

Một tổ chức giáo dục muốn xây dựng **Edu Mentor Platform**, một ứng dụng Web theo kiến trúc **Monolithic Architecture** nhằm kết nối học viên với các mentor/chuyên gia trong lĩnh vực Công nghệ thông tin.

Mục tiêu:

* Cho phép học viên học các khóa học trực tuyến.
* Đặt lịch mentoring 1-1 với mentor.
* Thanh toán học phí.
* Quản lý khóa học.
* Quản lý mentor.
* Quản lý lịch học.

Trong giai đoạn đầu, hệ thống sử dụng **Monolithic Architecture**, tuy nhiên cần thiết kế đủ tốt để có thể chuyển sang Microservices khi hệ thống phát triển.

---

# Các nghiệp vụ cốt lõi

## 1. User Management

Hệ thống có ba vai trò:

* Student
* Mentor
* Admin

Các chức năng:

* Đăng ký
* Đăng nhập
* JWT Authentication
* Refresh Token
* Authorization theo Role
* Quản lý hồ sơ
* Email Verification
* Quên mật khẩu
* Đổi mật khẩu
* Quản lý trạng thái tài khoản

---

## 2. Course & Skill Management

Mentor có thể:

* Tạo khóa học video.
* Chỉnh sửa khóa học.
* Quản lý kỹ năng có thể giảng dạy.

### Yêu cầu đặc biệt

Không được lưu danh sách kỹ năng bằng:

* Array
* JSON
* CSV
* Chuỗi phân tách bằng dấu phẩy

Database phải được **chuẩn hóa (Normalization)**.

Thiết kế phải hỗ trợ:

* Dynamic Search
* Filter nhiều kỹ năng
* Ranking mentor
* Thống kê
* Join hiệu quả
* Dễ mở rộng

Hãy đề xuất mô hình dữ liệu phù hợp và giải thích lý do.

---

## 3. Booking Mentoring

Student có thể:

* Xem lịch rảnh của mentor.
* Đặt lịch học 1-1.
* Hủy lịch.
* Đổi lịch.

### Yêu cầu

Không được xảy ra **Double Booking**.

Hệ thống phải đảm bảo:

* Data Consistency
* Transaction Management
* Isolation Level phù hợp
* Concurrency Control
* Atomicity

Hãy đề xuất giải pháp kỹ thuật để xử lý vấn đề này.

---

## 4. Course Learning

Student có thể:

* Đăng ký khóa học.
* Xem video.
* Theo dõi tiến độ học.
* Đánh dấu hoàn thành bài học.

---

## 5. Review & Rating

Student sau khi hoàn thành khóa học hoặc buổi mentoring có thể:

* Đánh giá mentor.
* Đánh giá khóa học.
* Viết nhận xét.

Hệ thống cần tránh spam và đánh giá trùng lặp.

---

## 6. Search

Student có thể tìm kiếm:

* Mentor
* Course
* Skill

Có thể lọc theo:

* Skill
* Giá
* Rating
* Kinh nghiệm
* Danh mục
* Mức độ

Tìm kiếm phải có hiệu năng tốt khi dữ liệu tăng lên.

---

## 7. Notification

Hệ thống gửi thông báo:

* Đặt lịch thành công.
* Nhắc lịch học.
* Thanh toán thành công.
* Hoàn thành khóa học.

Hãy đề xuất cơ chế xử lý phù hợp.

---

# Yêu cầu phi chức năng

Hệ thống cần đáp ứng:

* Monolithic Architecture
* RESTful API
* Clean Architecture
* SOLID
* Clean Code
* Dễ bảo trì
* Dễ mở rộng
* Type-safe
* Hiệu năng tốt
* Bảo mật
* Logging
* Monitoring
* Testing
* CI/CD Ready

---

# Nhiệm vụ

Hãy đề xuất một bộ **Tech Stack hoàn chỉnh**, bao gồm nhưng không giới hạn:

## Backend

* Programming Language
* Framework
* Build Tool
* ORM
* Validation
* Mapping
* Security
* Authentication
* Authorization
* Scheduling
* Caching
* Email
* File Storage
* API Documentation

---

## Frontend

* Framework
* UI Library
* State Management
* Routing
* HTTP Client
* Form Validation
* Styling
* Notification

---

## Database

* Database chính
* Migration Tool
* Connection Pool
* Indexing Strategy
* Database Normalization

---

## Infrastructure

* Docker
* Reverse Proxy
* Object Storage
* Message Queue (nếu cần)
* Cache
* Monitoring
* Logging

---

## Development Tools

* IDE
* Git Workflow
* Testing Framework
* API Testing
* Code Quality
* Build Automation

---

# Với mỗi công nghệ, hãy trình bày theo cấu trúc

## 1. Công nghệ được đề xuất

Ví dụ:

* Spring Boot
* Spring Security
* PostgreSQL
* React
* Redis

---

## 2. Vai trò trong hệ thống

Giải thích công nghệ này dùng để giải quyết vấn đề gì.

---

## 3. Lý do lựa chọn

Giải thích vì sao công nghệ này phù hợp với yêu cầu nghiệp vụ và kiến trúc.

---

## 4. Ưu điểm

Liệt kê các ưu điểm nổi bật.

---

## 5. Nhược điểm

Nêu các hạn chế hoặc trade-off cần cân nhắc.

---

## 6. Tại sao không chọn phương án khác

Ví dụ:

* PostgreSQL vs MySQL
* React vs Angular
* Redis vs Memcached
* Maven vs Gradle
* JWT vs Session
* MinIO vs AWS S3

Đưa ra so sánh và giải thích lý do lựa chọn.

---

# Đầu ra mong muốn

Kết quả cần được trình bày theo các mục sau:

1. Tổng quan kiến trúc hệ thống.
2. Sơ đồ Tech Stack tổng thể (dạng bảng).
3. Đề xuất Tech Stack cho từng tầng của hệ thống.
4. Phân tích ưu, nhược điểm của từng công nghệ.
5. So sánh với các phương án thay thế.
6. Phân tích mức độ phù hợp với yêu cầu nghiệp vụ.
7. Đánh giá khả năng mở rộng trong tương lai.
8. Kết luận và bộ Tech Stack được khuyến nghị cuối cùng cùng với lý do thuyết phục.

# Tóm tắt giải pháp Tech Stack (Edu Mentor Platform)

## 1. Công nghệ đề xuất

| Thành phần | Công nghệ             |
| ---------- | --------------------- |
| Backend    | Java + Spring Boot    |
| Security   | Spring Security + JWT |
| Database   | PostgreSQL            |
| Cache      | Redis                 |
| Frontend   | ReactJS + TypeScript  |
| ORM        | Spring Data JPA       |
| API Docs   | Swagger / OpenAPI     |
| Storage    | MinIO / AWS S3        |
| Messaging  | RabbitMQ (optional)   |
| DevOps     | Docker + Nginx        |

---

## 2. Lý do chọn (cho khách hàng)

***Ổn định cao**: Spring Boot + PostgreSQL là bộ công nghệ enterprise đã được kiểm chứng.
***Dễ tuyển dụng**: Java + React phổ biến → giảm rủi ro nhân sự.
***Chi phí thấp**: dùng open-source, không phụ thuộc cloud ngay từ đầu.
***Hiệu năng tốt**: đáp ứng booking, search, course và rating.
***Dễ mở rộng**: có thể tách microservices sau này (auth, booking, course).
***Bảo trì dễ**: cấu trúc rõ ràng, cộng đồng lớn, tài liệu nhiều.

---

## 3. Nhận xét & phản biện (Architecture Review)

### Điểm mạnh

* Kiến trúc monolith hợp lý cho giai đoạn đầu.
* PostgreSQL + JPA phù hợp dữ liệu quan hệ phức tạp (booking, user-role, course).
* Redis giải quyết tốt cache + chống double booking.
* Spring Security đảm bảo bảo mật chuẩn enterprise.
* React giúp UI linh hoạt, dễ mở rộng.

---

### Điểm yếu

* Monolith có thể khó scale khi traffic tăng mạnh.
* Spring Boot system có thể “nặng” nếu thiết kế module không tốt.
* Redis + booking concurrency nếu không thiết kế kỹ dễ sai logic.
* Search nâng cao có thể cần thêm Elasticsearch (chưa có trong stack).

---

### Trade-off

* Đơn giản ban đầu ↔ Khả năng mở rộng về sau
* Monolith nhanh triển khai ↔ Microservices linh hoạt hơn
* JPA dễ dùng ↔ Performance tuning phức tạp khi data lớn
* Redis tăng tốc ↔ Tăng độ phức tạp hệ thống

---

### Phương án thay thế

* PostgreSQL ↔ MySQL (MySQL đơn giản hơn nhưng ít mạnh về query phức tạp)
* Redis ↔ Không dùng cache (đơn giản nhưng giảm performance)
* React ↔ Vue (Vue nhẹ hơn nhưng ít enterprise hơn)
* JWT ↔ Session (Session dễ quản lý nhưng khó scale)
* MinIO ↔ AWS S3 (S3 ổn định hơn nhưng tốn chi phí)

---

## Kết luận

* Mức độ phù hợp: **9/10**
* Phù hợp tốt cho hệ thống giáo dục quy mô vừa & lớn
* Có khả năng mở rộng 3–5 năm
* Cần chú ý thiết kế booking + search + module hóa monolith

Đây là bộ tech stack **cân bằng tốt giữa: hiệu năng – chi phí – khả năng mở rộng – tốc độ phát triển**


## Nhiệm vụ 2

Prompt: Phân tích nghiệp vụ & xác định thực thể cốt lõi Database (Edu Mentor Platform)
Vai trò

Bạn là một Senior System Analyst, Database Architect và Domain-Driven Design Expert với hơn 10 năm kinh nghiệm thiết kế hệ thống LMS, booking platform và marketplace.

Nhiệm vụ của bạn là phân tích nghiệp vụ và bóc tách toàn bộ domain model, từ đó xác định:

Các entity cốt lõi trong database
Các thuộc tính quan trọng của từng entity
Các mối quan hệ giữa các entity
Thiết kế ERD logic chuẩn hoá (tối thiểu 3NF)
Bối cảnh hệ thống

Hệ thống Edu Mentor Platform là nền tảng kết nối:

Student (học viên)
Mentor (giảng viên / chuyên gia IT)
Admin

Các nghiệp vụ chính:

User Management
Đăng ký / đăng nhập
Phân quyền theo role
Quản lý hồ sơ user và mentor profile
Course Management
Mentor tạo khóa học
Khóa học gồm nhiều bài học video
Student đăng ký khóa học
Booking Mentoring
Student đặt lịch 1-1 với mentor
Xem lịch trống của mentor
Tránh double booking
Skill Management (RẤT QUAN TRỌNG)
Mentor khai báo kỹ năng có thể giảng dạy
Student tìm kiếm mentor theo kỹ năng
Ranking mentor theo skill

YÊU CẦU BẮT BUỘC:

Không được lưu skill bằng:
Array
JSON
CSV
String phân tách (ví dụ: "Java,Spring,SQL")

Skill phải được thiết kế theo mô hình quan hệ chuẩn hoá (Many-to-Many relationship).

Review & Rating
Student đánh giá mentor và khóa học
Chống duplicate review
Yêu cầu phân tích

Bạn phải thực hiện theo các bước:

Bước 1: Bóc tách Domain
Xác định toàn bộ core entities
Phân loại:
Core entity
Supporting entity
Junction entity (relationship table)
Bước 2: Thiết kế thuộc tính

Với mỗi entity, xác định:

Primary key
Foreign key
Attribute quan trọng
Ràng buộc dữ liệu (constraints)
Bước 3: Thiết kế quan hệ
1-1
1-N
N-N (đặc biệt Skill - Mentor)
Giải thích rõ cardinality
Bước 4: Thiết kế Skill (quan trọng nhất)
Thiết kế bảng Skill riêng
Thiết kế bảng trung gian Mentor_Skill
Giải thích tại sao không dùng array/JSON
Đề xuất index để tối ưu search theo skill
Bước 5: Chuẩn hoá database
Đảm bảo 1NF, 2NF, 3NF
Tránh duplication dữ liệu
Tối ưu cho query search và filter
Output yêu cầu

Trình bày theo format:

Danh sách entities cốt lõi
ERD mô tả bằng text (hoặc bảng quan hệ)
Chi tiết từng entity (attributes + constraints)
Quan hệ giữa các entity
Thiết kế Skill system (bắt buộc chi tiết)
Nhận xét thiết kế (trade-off + tối ưu)
Yêu cầu chất lượng
Không chỉ liệt kê, phải có phân tích logic
Ưu tiên thiết kế thực tế có thể implement bằng Spring Boot + JPA
Đảm bảo dễ mở rộng khi scale
Tối ưu cho search theo skill và booking
Thiết kế phải đúng chuẩn hệ thống production

# Danh sách Entity cốt lõi - Edu Mentor Platform

## 1. User

* user_id (PK)
* email (unique)
* password_hash
* full_name
* phone
* role (STUDENT / MENTOR / ADMIN)
* status (ACTIVE / INACTIVE / BANNED)
* created_at
* updated_at

---

## 2. MentorProfile

* mentor_id (PK, FK -> User.user_id)
* headline
* bio
* experience_years
* hourly_rate
* rating_avg
* total_reviews
* created_at
* updated_at

---

## 3. StudentProfile

* student_id (PK, FK -> User.user_id)
* education_level
* bio
* created_at
* updated_at

---

## 4. Skill

* skill_id (PK)
* name (unique)
* description
* created_at

---

## 5. MentorSkill (Junction Table)

* mentor_id (PK, FK -> MentorProfile.mentor_id)
* skill_id (PK, FK -> Skill.skill_id)
* level (BEGINNER / INTERMEDIATE / EXPERT)
* years_experience
* created_at

---

## 6. Course

* course_id (PK)
* mentor_id (FK -> MentorProfile.mentor_id)
* title
* description
* price
* status (DRAFT / PUBLISHED)
* created_at
* updated_at

---

## 7. CourseSection

* section_id (PK)
* course_id (FK -> Course.course_id)
* title
* order_index

---

## 8. Lesson

* lesson_id (PK)
* section_id (FK -> CourseSection.section_id)
* title
* video_url
* duration
* order_index

---

## 9. Enrollment

* enrollment_id (PK)
* student_id (FK -> User.user_id)
* course_id (FK -> Course.course_id)
* progress_percent
* status (ACTIVE / COMPLETED)
* enrolled_at

---

## 10. Booking

* booking_id (PK)
* student_id (FK -> User.user_id)
* mentor_id (FK -> MentorProfile.mentor_id)
* start_time
* end_time
* status (BOOKED / CANCELLED / COMPLETED)
* created_at

---

## 11. Review

* review_id (PK)
* student_id (FK -> User.user_id)
* mentor_id (FK -> MentorProfile.mentor_id, nullable)
* course_id (FK -> Course.course_id, nullable)
* rating (1-5)
* comment
* created_at

Constraint:

* UNIQUE(student_id, mentor_id, course_id)

---

## 12. Notification

* notification_id (PK)
* user_id (FK -> User.user_id)
* type
* content
* is_read
* created_at

---

## 13. Payment

* payment_id (PK)
* user_id (FK -> User.user_id)
* amount
* method
* status
* created_at

---

## 14. AvailabilitySlot

* slot_id (PK)
* mentor_id (FK -> MentorProfile.mentor_id)
* start_time
* end_time
* is_booked

---

## 15. RefreshToken

* token_id (PK)
* user_id (FK -> User.user_id)
* token
* expired_at
* revoked


## Nhiệm vụ 3

# Prompt: Generate PlantUML ERD từ bộ Entity đã chốt (Edu Mentor Platform)

## Vai trò

Bạn là một **Senior Database Architect** chuyên thiết kế ERD chuẩn production bằng **PlantUML** cho hệ thống enterprise.

Nhiệm vụ của bạn là chuyển toàn bộ danh sách entity đã cung cấp thành **một sơ đồ ERD hoàn chỉnh bằng PlantUML**.

---

# Bối cảnh hệ thống

Hệ thống: **Edu Mentor Platform**

Mục tiêu: kết nối Student với Mentor để học khóa học và đặt lịch 1-1.

---

# Danh sách entity bắt buộc sử dụng

Bạn PHẢI sử dụng đúng các entity sau:

* User
* MentorProfile
* StudentProfile
* Skill
* MentorSkill
* Course
* CourseSection
* Lesson
* Enrollment
* Booking
* Review
* Notification
* Payment
* AvailabilitySlot
* RefreshToken

---

# Quy tắc thiết kế ERD

## 1. General Rules

* Dùng cú pháp PlantUML `entity`
* Có đầy đủ:

  * Primary Key (PK)
  * Foreign Key (FK)
* Không thêm entity mới ngoài danh sách trên
* Không bỏ entity nào

---

## 2. Relationship Rules

Thiết kế quan hệ chính xác:

* User 1–1 StudentProfile
* User 1–1 MentorProfile
* MentorProfile 1–N Course
* Course 1–N CourseSection
* CourseSection 1–N Lesson
* StudentProfile 1–N Enrollment
* Course 1–N Enrollment
* StudentProfile 1–N Booking
* MentorProfile 1–N Booking
* StudentProfile 1–N Review
* Course 1–N Review
* MentorProfile 1–N Review
* User 1–N Notification
* User 1–N RefreshToken
* MentorProfile 1–N AvailabilitySlot
* MentorProfile N–N Skill thông qua MentorSkill

---

## 3. Skill System (QUAN TRỌNG)

Bắt buộc:

* Skill là entity độc lập
* MentorSkill là bảng trung gian
* Không được dùng array / JSON / string list
* Phải thể hiện rõ:

  * mentor_id
  * skill_id
  * level
  * years_experience

---

## 4. Chuẩn PlantUML Output

Chỉ được output theo format:

```plantuml
@startuml

entity User {
  +user_id : bigint <<PK>>
}

entity Skill {
  +skill_id : bigint <<PK>>
}

User ||--|| MentorProfile
MentorProfile ||--o{ MentorSkill
Skill ||--o{ MentorSkill

@enduml
```

---

## 5. Yêu cầu kỹ thuật

* Chuẩn hóa dữ liệu (3NF)
* Không dư thừa dữ liệu
* Quan hệ rõ ràng, không ambiguous
* Tối ưu cho:

  * booking concurrency
  * skill-based search
  * course hierarchy
  * review system

---

## 6. Output bắt buộc

CHỈ trả về:

* 1 block PlantUML duy nhất
* Không giải thích
* Không markdown khác
* Không text ngoài code