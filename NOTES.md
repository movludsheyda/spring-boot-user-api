# NOTES — demo-project öyrənmə qeydləri

> Kodda yalnız qısa şərhlər qalır. Uzun izahlar, analogiyalar və sual–cavablar buradadır.
> Kodda `// bax NOTES.md → X` görsən, burada **X** bölməsini aç.

**Mündəricat**
1. [Layihə xəritəsi](#1-layihə-xəritəsi)
2. [Spring əsasları](#2-spring-əsasları)
3. [Entity və JPA](#3-entity-və-jpa)
4. [DTO](#4-dto)
5. [Service reseptləri](#5-service-reseptləri)
6. [Validation və xətalar](#6-validation-və-xətalar)
7. [Testlər](#7-testlər)
8. [Sual–Cavab](#8-sualcavab)
9. [Açıq bug-lar və TODO](#9-açıq-bug-lar-və-todo)
10. [Logging](#10-logging)
11. [Layihə faylları: nə nədir](#11-layihə-faylları-nə-nədir)
12. [Debugging](#12-debugging)

---

## 1. Layihə xəritəsi

🍽️ **Restoran analogiyası**

| Layer | Restoranda | Nə edir | SQL bilir? |
|---|---|---|---|
| **Controller** | Ofisiant | HTTP sorğunu qəbul edir, Service-ə ötürür, cavabı qaytarır | ❌ |
| **Service** | Mətbəx | Əsl iş buradadır: yoxlama, çevirmə, qaydalar | ❌ (Repository vasitəsilə) |
| **Repository** | Anbar | DB ilə danışır (`findById`, `save`...) | ✅ (Spring özü yazır) |
| **Entity** | Anbardakı məhsul | DB cədvəlinin Java forması | — |
| **DTO** | Sifariş forması / menyu | Client ilə nə gəlib-gedəcəyini müəyyən edir | — |

**Bir sorğunun yolu** (`POST /products`):
```
Client (JSON)
  → Controller   @Valid @RequestBody ProductRequestDTO   (yoxla, JSON → Java)
  → Service      new Product() → set... → repository.save(product)
  → Repository   INSERT INTO products ...
  ← Service      convertToDTO(saved) → ProductResponseDTO
  ← Controller   JSON cavab
Client
```

**Fayllar**

| Mövzu | Product | User | Category |
|---|---|---|---|
| Entity | `Product` | `User` | `Category` |
| Repository | `ProductRepository` | `UserRepository` | `CategoryRepository` |
| Service | `ProductService` | `UserService` | `CategoryService` |
| Controller | `ProductController` | `UserController` | `CategoryController` |
| Request DTO | `ProductRequestDTO` | `UserRequestDTO` | `CategoryRequestDTO` |
| Response DTO | `ProductResponseDTO` | `UserResponseDTO` | `CategoryResponseDTO` |
| Test | `ProductServiceTest`, `ProductControllerTest` | — | `CategoryServiceTest` |

Ortaq: `GlobalExceptionHandler` (400, 404, 500), `exception/ResourceNotFoundException`.

---

## 2. Spring əsasları

| Annotasiya / anlayış | Nə edir |
|---|---|
| `@Service`, `@RestController` | Spring bu class-dan özü **bir obyekt (bean)** yaradır və idarə edir |
| **Dependency Injection (DI)** | Class öz asılılığını `new` ilə yaratmır, **konstruktorda istəyir**, Spring özü verir |
| **IoC** (Inversion of Control) | Obyektləri sən yox, Spring idarə edir. Faydası: *loose coupling* |
| `final` field | Asılılıq bir dəfə verilir, sonra dəyişdirilə bilməz |
| `@RestController` | Bu class HTTP sorğularına JSON ilə cavab verir |
| `@RequestMapping("/users")` | Controller-in **base path**-i. `HelloController`-də yoxdur, çünki tək metod var və tam path metodun üstündə yazılıb |
| `@GetMapping("/{id}")` + `@PathVariable` | URL-dən dəyəri götürür: `/users/5` → `id = 5` |
| `@RequestBody` | Jackson kitabxanası JSON-u Java obyektinə çevirir |

🧸 Mətbəx özü üçün anbar tikmir (`new` etmir). Restoran rəhbərliyi (Spring) hazır anbarı mətbəxə verir (konstruktor).

---

## 3. Entity və JPA

### Annotasiyalar

| Annotasiya | Mənası |
|---|---|
| `@Entity` | Bu class DB-də bir cədvələ uyğundur |
| `@Table(name = "users")` | Cədvəlin adı (`CREATE TABLE users`) |
| `@Id` | Primary key |
| `@GeneratedValue(strategy = IDENTITY)` | DB auto-increment: 1, 2, 3... (User, Category) |
| `@GeneratedValue` (strategiyasız) | Hibernate sequence işlədir və id-ləri **50-lik bloklarla** ayırır. Product id-nin 302 olmasının səbəbi budur |
| `@NoArgsConstructor` | JPA üçün mütləqdir: Hibernate obyekti boş konstruktorla yaradır |

### Niyə entity-lərdə `@Data` yox, `@Getter/@Setter`?

`@Data` özü `toString`, `equals` və `hashCode` yaradır. Product → Category → products → Product... Bu metodlar bir-birini sonsuz çağırır və `StackOverflowError` verir. Ona görə entity-lərdə `@Getter @Setter @NoArgsConstructor` işlədirik. **DTO-larda `@Data` qalır**, çünki DTO-larda əlaqə yoxdur.

### Product ↔ Category əlaqəsi

| | Product (`@ManyToOne`) | Category (`@OneToMany(mappedBy = "category")`) |
|---|---|---|
| Tərəf | **Owning side** | **Inverse side** |
| DB-də | `products.category_id` FK burada | Cədvəldə heç nə yoxdur |
| Mənası | FK-ni bu tərəf idarə edir | "Bu əlaqəni mən idarə etmirəm, Product-dakı `category` field-i idarə edir" |

- `@JoinColumn(name = "category_id")`: FK column-un adı.
- `mappedBy = "category"`: Product class-ındakı **Java field-in adı** (`private Category category`).
- "Owning side" o demək deyil ki, Product Category-nin sahibidir. Bu sadəcə JPA termini­dir. FK hansı tərəfdədirsə, owning side odur.

### Sonsuz JSON loop (müsahibə sualı)

```
Entity qaytarsaq:  Category → products[] → Product → category → Category → products[] → ...
                   Jackson dayanmadan yazır → HttpMessageNotWritableException
DTO qaytarsaq:     CategoryResponseDTO { id, name }   ← products yoxdur → dövrə qırılır ✅
```
Niyə 500 yox, **200** gəlirdi? Jackson cavabı yazmağa başlayanda status (200) artıq göndərilmişdi. JSON yarımçıq kəsildi, xəta isə yalnız server logunda göründü.

### Repository: metodlar haradan gəlir?

`interface ProductRepository extends JpaRepository<Product, Long>` daxilən boşdur, amma bu metodlar miras yolu ilə gəlir:

| Metod | SQL (təxminən) |
|---|---|
| `findAll()` | `SELECT * FROM products` |
| `findById(id)` | `SELECT * FROM products WHERE id = ?` |
| `save(yeni)` | `INSERT INTO products ...` |
| `save(mövcud)` | `UPDATE products SET ... WHERE id = ?` |
| `deleteById(id)` | `DELETE FROM products WHERE id = ?` |
| `count()` | `SELECT COUNT(*) FROM products` |

🔍 IntelliJ: `findById` üzərində **Cmd+B** səni `CrudRepository`-yə aparır.

---

## 4. DTO

### Request vs Response

| | **RequestDTO** | **ResponseDTO** |
|---|---|---|
| İstiqamət | Client → Server | Server → Client |
| Harada | Controller parametri (`@RequestBody`) | Controller/Service-in return tipi |
| Validation | ✅ (`@NotBlank`, `@Email`...) | ❌ |
| Öz `id` | ❌ (DB verir, update-də isə URL-də gəlir) | ✅ |
| Başqa obyekt | **id** ilə (`categoryId`) | **ad** ilə (`categoryName`) |

**Qayda:** parametr nə **gəlir** (RequestDTO), return tipi nə **gedir** (ResponseDTO).

### id qaydaları

| | **Öz id-si** (productId, userId) | **Başqasının id-si** (categoryId) |
|---|---|---|
| Create | DB özü verir, client hələ bilmir ❌ | Client seçir: "bu məhsul **hansı** kateqoriyaya aiddir" ✅ |
| Update | **URL-də** gəlir: `PUT /products/5` | Body-də gəlir |
| RequestDTO-da? | ❌ | ✅ |

🧸 Restoranda deyirsən: "**3 nömrəli masaya** bir pizza". Pizzanın nömrəsini mətbəx (DB) yazır, masanın nömrəsini isə sən deyirsən.

**Niyə ad yox, id?** Ad təkrarlana və səhv yazıla bilər ("electronics" ≠ "Electronics"). id isə unikaldır, `findById` ilə dərhal tapılır.

**Niyə client-ə id veririk?** Client sonra həmin obyektə müraciət etməlidir: `GET/PUT/DELETE /products/5`. Dropdown-da istifadəçi adı görür, frontend isə id göndərir.

```
Server id-ni VERİR (ResponseDTO) → client yadda saxlayır → GERİ göndərir (URL-də və ya categoryId kimi)
```

**Qısa qayda: client-dən id gəlir, client-ə ad gedir.**

### Niyə `ProductResponseDTO.categoryName` String-dir?

Entity-də `Category category` (bütöv obyekt) var. Response-da isə yalnız `String categoryName` var. Obyekti qaytarsaq, sonsuz loop və artıq məlumat yaranar (bax [3](#sonsuz-json-loop-müsahibə-sualı)).

---

## 5. Service reseptləri

### Adlandırma qaydası (hər 3 service-də eyni)

| Metod | Görünüş | Qaytarır | Kim işlədir |
|---|---|---|---|
| `getXById(id)` | `public` | **DTO** | Controller |
| `findXOrThrow(id)` | `private` | **Entity** | Service-in öz metodları (get, update, delete) |
| `convertToDTO(entity)` | `private` | DTO | Service |
| `applyRequest(entity, request)` | `private` | `void` | Service (create/update) |

**Niyə private metod entity qaytarır?** Çünki `save()` yalnız **entity** qəbul edir. DTO-nu save etmək olmur.

**Exception-u yalnız bir yerdə yazırıq:** `findXOrThrow` içində. `getXById`, `updateX` və `deleteX` onu çağırır, exception oradan yuxarı ötürülür.

### Resept cədvəli: tap → dəyiş → saxla → çevir

| Metod | Tap | Dəyiş | Saxla | Çevir |
|---|---|---|---|---|
| `getAll` | `findAll()` | — | — | hər birini `convertToDTO` |
| `getById` | `findXOrThrow(id)` | — | — | `convertToDTO` |
| `create` | **`new X()`** | `set...` / `applyRequest` | `save` | `convertToDTO` |
| `update` | **`findXOrThrow(id)`** | `set...` / `applyRequest` | `save` | `convertToDTO` |
| `delete` | `findXOrThrow(id)` (qoruyucu) | — | `deleteById` | — |

### create vs update

| | create | update |
|---|---|---|
| Obyekt haradan | `new Product()`: boş qutu | `findProductOrThrow(id)`: DB-dəki mövcud qutu |
| Sonra | Qutunu doldururuq | Qutunun üstünə yazırıq |

🧸 `existing` dəyişəni qutunun özü deyil, **qutuya aparan ünvandır**. `applyRequest(existing, request)` metoduna bu ünvan verilir və metod eyni qutunu dəyişir. Ona görə `applyRequest` heç nə qaytarmır (`void`).

### applyRequest vs set/get

```java
// Variant A: birbaşa (CategoryService, ProductService)
category.setName(request.getName());

// Variant B: köməkçi metod (UserService)
applyRequest(user, request);   // içində: user.setName(...); user.setEmail(...);
```
Nəticə eynidir. `applyRequest` create və update-də **eyni sətirləri təkrar yazmamaq** üçündür.

| | `applyRequest` | `convertToDTO` |
|---|---|---|
| İstiqamət | RequestDTO → Entity | Entity → ResponseDTO |
| Qaytarır | `void` (verilən entity-ni dəyişir) | Yeni DTO |

### Niyə `save` mütləqdir? (save bug)

- `setName` yalnız **RAM-dakı** Java obyektini dəyişir və DB-yə heç nə yazmır.
- Service-də `@Transactional` yoxdur, ona görə Hibernate dəyişikliyi özü DB-yə yazmır ("dirty checking", sonra öyrənəcəyik).
- 🐞 Bug-lı versiya `return convertToDTO(existingCategory);` belə nəticə verir: client 200 + "Books" görür, amma DB-də hələ "Electronics" qalır. Növbəti GET yenə "Electronics" qaytarır.

### `convertToDTO`-da niyə `if (category != null)`?

Product-ın kateqoriyası olmaya bilər. `null.getName()` → `NullPointerException`. `if` olmasa, kateqoriyasız bir product bütün `getAllProducts()` sorğusunu çökdürər.

---

## 6. Validation və xətalar

```
Client səhv JSON göndərir
  → @Valid (Controller)
  → validation failure
  → MethodArgumentNotValidException
  → @ExceptionHandler tutur (GlobalExceptionHandler)
  → handleValidationException(ex) → HTTP 400 + {field: message}
```

### `@Valid` uğursuz olanda: `throw` sətri haradadır?

Annotasiyalar (`@NotBlank`...) özləri heç nə yoxlamır, sadəcə **etiketdir** (stiker). Yoxlamanı **Validator** (Hibernate Validator) edir. `throw`-u isə **Spring özü** öz kodunun içində yazır, sən onu görmürsən.

Nümunə: `POST /products` + `{"name": "", "price": 10}`
```
1. Tomcat → DispatcherServlet: "POST /products → ProductController.create"
2. Spring metodu çağırmazdan ƏVVƏL parametri hazırlayır:
   a) @RequestBody → Jackson JSON-u ProductRequestDTO obyektinə çevirir
   b) @Valid → Validator etiketləri oxuyur: name @NotBlank, "" → SƏHV
      (bütün sahələri yoxlayır, birinci səhvdə dayanmır)
   c) Səhv var → Spring: throw new MethodArgumentNotValidException(...)
3. create() metodunun içi HEÇ VAXT işləmir → Service, repository, DB-yə toxunulmur
4. DispatcherServlet: "bu tip üçün @ExceptionHandler varmı?" → handleValidationException → 400
```

| | Uğurlu yol | Uğursuz yol |
|---|---|---|
| Axın | Request → DTO → @Valid ✅ → Service → save → DB → ResponseDTO → 200 | Request → DTO → @Valid ❌ → **Spring throw edir** → Handler → 400 |
| `throw`-u kim yazır | `findProductOrThrow`: **sən** | Spring-in öz kodu: **görünmür** |

### `ResponseEntity<T>` və generics

**Generics** (`<...>`) qutunun etiketidir: "içində nə var?" `List<Product>` = içində Product-lar olan siyahı.
**`ResponseEntity<T>`** = HTTP cavabının özü (**status + headers + body**), `T` body-nin tipidir.

| Yazılış | Body | Nümunə |
|---|---|---|
| `ResponseEntity<String>` | sadə mətn | `"Product not found"` |
| `ResponseEntity<ProductResponseDTO>` | bir məhsul | `{"id":402,...}` |
| `ResponseEntity<List<ProductResponseDTO>>` | siyahı | `[{...},{...}]` |
| `ResponseEntity<Map<String, String>>` | açar → mətn | `{"name":"cannot be blank"}` |
| `ResponseEntity<Void>` | body yoxdur | delete → 204 |
| `ResponseEntity<?>` | **istənilən tip** (wildcard), compiler yoxlamır | tip məlumdursa, dəqiq tipi yaz |

`Map<String, String>` vs `Map<String, Object>`: dəyərin tipi. 404 handler-də `404` rəqəmdir, `"Not Found"` mətndir → hər ikisini saxlayan `Object`.

### `getBindingResult`, `getFieldErrors`... haradan gəlir?

Spring class-larının metodlarıdır. Əzbərləmə, **zənciri** başa düş:
```
ex                          MethodArgumentNotValidException: "şikayət vərəqi"
 └─ .getBindingResult()     BindingResult: "yoxlama hesabatı"
     └─ .getFieldErrors()   List<FieldError>: "səhv olan sahələrin siyahısı"
         └─ hər FieldError:
              .getField()           → "name"                          (hansı sahə)
              .getDefaultMessage()  → "Product name cannot be blank"  (DTO-dakı message=)
              .getRejectedValue()   → ""                              (client nə göndərib)
```
- `for (FieldError error : ...)`: `getFieldErrors()` `List<FieldError>` qaytarır, `for` dəyişəni elementin tipində olmalıdır (`for (Product p : products)` kimi).
- `ResponseEntity.badRequest().body(errors)`: sifariş kimi: "status 400 olsun" → "içinə bunu qoy". Eynisi: `.status(400).body(...)`. Digəri: `ResponseEntity.ok(x)` → 200.
- 🔍 IntelliJ: metodun adına **Cmd + klik** → Spring-in kodu açılır, nə qaytardığını görürsən. **F1** → qısa sənəd. `ex.` yazıb gözlə → bütün metodlar tipləri ilə.

| Annotasiya | Yoxlayır |
|---|---|
| `@NotBlank` | null, "" və "   " ola bilməz |
| `@Size(min, max)` | Uzunluq |
| `@NotNull` | null ola bilməz (rəqəmlər üçün) |
| `@Positive` | > 0 |
| `@Email` | Format. ⚠️ null-u keçərli sayır, ona görə yanında `@NotBlank` lazımdır |

- `@Valid` **yalnız Controller-də** işləyir (`@Valid @RequestBody ...`).
- Validation annotasiyaları **RequestDTO**-da olur, entity-də yox.

### `GlobalExceptionHandler`: 5 handler

🍽️ Restoranın **şikayət masası**. Hər işçi yalnız öz növ problemi ilə məşğul olur. Spring həmişə **ən dəqiq** handler-i seçir, `Exception.class` sonuncu seçimdir.

| # | Exception | Nə vaxt | Status | Log |
|---|---|---|---|---|
| 1 | `MethodArgumentNotValidException` | `@Valid` pozulub (boş ad, mənfi qiymət) | **400** | WARN |
| 2 | `ResourceNotFoundException` (bizim) | **obyekt** yoxdur: `/products/99999` | **404** | WARN |
| 3 | `MethodArgumentTypeMismatchException`, `HttpMessageNotReadableException` | id rəqəm deyil (`/products/abc`), səhv JSON | **400** | WARN |
| 4 | `NoResourceFoundException` (Spring-in) | **URL** yoxdur: `/prodcts` | **404** | WARN |
| 5 | `Exception` (hamısının atası) | gözlənilməz xəta = **bizim bug** | **500** | ERROR + stack trace |

- `@RestControllerAdvice`: "bu class bütün REST controller-lərdən gələn exception-ları tutur".
- ⚠️ `ResourceNotFoundException` (bizim, obyekt yoxdur) ≠ `NoResourceFoundException` (Spring-in, URL yoxdur).
- 500-də client-ə yalnız `"Something went wrong"` gedir. Daxili mesaj (class adları, SQL) hücumçuya məlumat verə bilər, ona görə yalnız log-a yazılır. 404-də `ex.getMessage()` client-ə gedir, çünki o mətni **biz özümüz** yazmışıq.
- **Yadda saxla (müsahibə):** "`Exception.class` handler hər şeyi tutur, Spring-in öz 400/404 xətalarını da. Ona görə onlar üçün ayrıca handler lazımdır (3 və 4). Daha tam həll: `extends ResponseEntityExceptionHandler`."
- Test (2026-12-15): #3 əlavə olunmazdan əvvəl `/products/abc` → **500 + ERROR** qaytarırdı, halbuki səhv client-in idi.

---

## 7. Testlər

### Mockito əsasları

| Kod | Mənası | 🧸 |
|---|---|---|
| `@ExtendWith(MockitoExtension.class)` | Mockito annotasiyalarını aktivləşdirir | |
| `@Mock Repository` | Saxta repository yaradır | Boş saxta anbar |
| `@InjectMocks Service` | **Əsl** service yaradır, mock-ları konstruktoruna verir | |
| `when(...).thenReturn(...)` | Mock-a deyirik: "bunu soruşsalar, bunu ver" | Səhnəni qururuq (bu test deyil!) |
| `any(Product.class)` | "Hansı Product gəlsə də" | |
| `verify(repo).save(...)` | "Bu metod çağırıldımı?" | Təhlükəsizlik kamerası 📹 |
| `assertEquals` / `assertThrows` | Nəticəni yoxlayır | |

- `when(...)` **yalnız mock-un** metoduna yazılır (repository). Service əsl obyektdir.
- Biz **service-i** test edirik. Repository saxtadır, ona görə onu birbaşa çağırmırıq.
- Mock default olaraq boş `Optional` qaytarır. Yenə də `when(...findById(99L)).thenReturn(Optional.empty())` yazırıq, çünki "DB-də 99 yoxdur" hekayənin bir cümləsidir və test oxunaqlı olur.
- Testdə `new Product()` **nə DB-də, nə mock-da** yaranır. Testin öz RAM-ında yaranan adi Java obyektidir və mock-a "bunu qaytar" deyə veririk.

### AAA + hekayə üsulu

Əvvəl **Azərbaycanca cümlələr**, sonra hər cümlənin altına kod. Nümunə (`updateCategory_shouldSave`):

```java
// ===== ARRANGE: dünyanı qur =====
// 1. Client yeni ad göndərir: Books
CategoryRequestDTO request = new CategoryRequestDTO("Books");
// 2. DB-də köhnə category var: id 1, ad Electronics
Category existingCategory = new Category();
existingCategory.setId(1L);
existingCategory.setName("Electronics");
// 3. Saxta anbardan id 1 soruşulsa, köhnə category-ni ver
when(categoryRepository.findById(1L)).thenReturn(Optional.of(existingCategory));
// 4. Saxta anbara save deyilsə, həmin category-ni geri ver
when(categoryRepository.save(existingCategory)).thenReturn(existingCategory);

// ===== ACT: əsl işi çağır =====
// 5. Service-ə de: id 1-i update et
CategoryResponseDTO result = categoryService.updateCategory(1L, request);

// ===== ASSERT: nəticəni yoxla =====
// 6. Ad Books olmalıdır
assertEquals("Books", result.getName());
// 7. save MÜTLƏQ çağırılmalıdır
verify(categoryRepository).save(existingCategory);
```

**create testində niyə `any(Category.class)`?** Service `new Category()` obyektini öz içində yaradır və test o obyekti görmür. Ona görə "hansı Category gəlsə də" deyirik.

### Testi yazanda service koduna baxmaq olar? (when koddan, assert tələbdən)

Bəli, baxmaq olar, bu "cheating" deyil. Amma testin iki hissəsi fərqli yerdən gəlir:

| Hissə | Haradan götürürsən | Niyə |
|---|---|---|
| **Arrange (`when`)** | Service **kodundan** | Kod hansı repository metodunu çağırır, mock-a onu öyrətməlisən |
| **Assert** | **Tələbdən** ("nə etməlidir?") | Assert-i koddan köçürsən, koddakı bug-ı da köçürürsən |

Nümunə: `createProduct` koduna baxıb assert yazsaydıq, kateqoriyanı heç yoxlamazdıq, çünki kod onu etmirdi (🐞 1). Bug-ı "categoryId gəlirsə, product kateqoriyaya bağlanmalıdır" **tələbi** tapdı.

### Testin flow-u: axın hara gedir? (`updateProduct` nümunəsi)

🚗 Sürücülük imtahanı: maşın (service) **realdır**, yol və svetoforlar (repository) **kartondandır**. Test etdiyimiz maşındır, Act isə "sür" deməkdir.

| # | Harada | Nə baş verir |
|---|---|---|
| 0 | Mockito | Saxta `productRepository` yaradır. **Real** `ProductService` yaradıb saxta repository-ni ona verir (`@InjectMocks`) |
| 1 | Test, Arrange | `request` və `existingProduct` test RAM-ında yaranır |
| 2 | Test, Arrange | `when(...)` heç nə işə salmır, sadəcə mock-un **dəftərinə** qayda yazır: "findById(1) soruşulsa, existingProduct ver" |
| 3 | Test, Act | `productService.updateProduct(1L, request)` → axın **service-ə keçir** ⤵ |
| 3a | Service | `findById(1)` → mock dəftərə baxır → `existingProduct` qaytarır |
| 3b | Service | `setName`, `setPrice` → bu, **testdəki həmin obyektin özü**dür, o dəyişir |
| 3c | Service | `save(existing)` → mock dəftərə baxır → obyekti geri qaytarır |
| 3d | Service | `convertToDTO` → DTO return olunur → axın **testə qayıdır** ⤴ |
| 4 | Test, Assert | `assertEquals` nəticəni yoxlayır |
| 5 | Test, Assert | `verify` mock-un **jurnalına** baxır: "bu metod çağırılıbmı?" (mock hər çağırışı qeyd edir) |

### `thenReturn` vs `thenAnswer`

| | `thenReturn(savedProduct)` | `thenAnswer(invocation -> invocation.getArgument(0))` |
|---|---|---|
| Nə qaytarır | **Bizim** əvvəlcədən hazırladığımız obyekti | Service-in **özünün qurub** save-ə verdiyi obyekti |
| Nə vaxt | Nəticə vacibdir, service-in qurduğu yox (məs. id yoxlamaq) | Service-in obyekti **necə qurduğunu** yoxlamaq lazımdır |
| Diqqət | | DB yoxdur, id verən yoxdur → `id = null` olur |

`createProduct_shouldSetCategory_whenCategoryIdGiven` testində `thenAnswer` lazımdır. `thenReturn` ilə kateqoriyanı hazır obyektə **biz özümüz** qoymuş olardıq və bug görünməzdi.

### Niyə `verify`? (assertEquals kifayət etmir)

📄 Analogiya: Word-də mətni dəyişdin, amma **Save basmadın**. Ekranda yeni mətn görünür (assert 🟢), diskdəki fayl isə köhnədir (DB dəyişməyib). `verify(save)` soruşur: "Save düyməsi basılıbmı?"

Bug-lı versiyada (save yoxdur) `setName` RAM-dakı obyekti artıq "Books" edib. `convertToDTO` da həmin obyekti çevirir, ona görə `result.getName()` = "Books" olur və **assertEquals keçir**. DB isə dəyişməyib.

Save yoxdursa (2026-12-09 layihənin kopyasında yoxlanılıb):

| Testdə nə var | Nəticə |
|---|---|
| `verify(...).save(...)` | 🔴 "Wanted but not invoked" |
| `verify` yoxdur, `when(save)` var | 🔴 `UnnecessaryStubbingException` (səhnə qurulub, amma save çağırılmayıb) |
| `verify` yoxdur, `when(save)` da yoxdur | 🟢 keçir → **bug gizli qalır** |

**`verify(findById(1L))` nə təsdiqləyir?** Metodun həqiqətən `1L` ilə çağırıldığını. Update testində bu artıqdır: `findById` çağırılmasaydı, service obyekti tapmazdı və assert onsuz da 🔴 olardı. Zərəri yoxdur, amma vacib olan `verify(save)`-dir.

**Qırmızı–yaşıl dövrü:** 🟢 yaşıl → save-i sil → 🔴 qırmızı (test tutdu!) → `git restore` → 🟢 yaşıl. Bu, testə güvənə biləcəyinin sübutudur.

### İki delete testi

Service:
```java
public void deleteProduct(Long id) {
    findProductOrThrow(id);           // 1) var? yoxdursa → 404
    productRepository.deleteById(id); // 2) sil
}
```

| | `deleteProduct_shouldCallDeleteById` | `..._shouldThrow..._whenProductDoesNotExist` |
|---|---|---|
| Hekayə | "Məhsul var, sil" (xoşbəxt yol) | "Məhsul yoxdur, silmə, 404 at" |
| ARRANGE | "1 soruşsalar, bu məhsulu ver" | "99 soruşsalar, boş qutu ver" |
| Service-də | Tapır ✅ → `deleteById(1L)` | Exception 💥 → `deleteById`-ə çatmır |
| ASSERT | `verify(...).deleteById(1L)` | `assertThrows(ResourceNotFoundException)` |
| Tutduğu bug | `deleteById` silinsə | Qoruyucu sətir silinsə (olmayan obyekt üçün 200) |

**TDD hekayəsi:**
1. Test 2 yazıldı → 🔴 (service exception atmırdı).
2. Service-ə `findProductOrThrow(id)` əlavə olundu → Test 2 🟢.
3. Test 1 🔴 oldu (anbar boş idi, exception atıldı).
4. Test 1-ə ARRANGE əlavə olundu (`new Product()` + `when findById`) → 🟢.

### Controller testləri (`ProductControllerTest`)

| | Service testi | Controller testi |
|---|---|---|
| Annotasiya | `@ExtendWith(MockitoExtension.class)` | `@WebMvcTest(ProductController.class)` |
| Saxta olan | Repository (`@Mock`) | Service (`@MockitoBean`) |
| Yoxlayır | Məntiq, save, exception | HTTP status: 200, 404, 400 |
| Alət | Metodu birbaşa çağırır | `mockMvc.perform(get("/products/1"))` |

---

## 8. Sual–Cavab

Bunlar sənin kodda yazdığın suallardır.

**ProductService: `categoryRepository` niyə əlavə etdik?**
Client `categoryId` göndərir. Service həmin id ilə kateqoriyanı DB-də tapmalıdır, bunun üçün `categoryRepository` lazımdır. `setCategoryFromRequest` → `findCategoryOrThrow` içində istifadə olunur.

**ProductServiceTest: `categoryRepository` mock-u heç yerdə istifadə olunmur, niyə əlavə etdik?**
`ProductService` konstruktoru iki repository istəyir, `@InjectMocks` isə ikisini də verməlidir. `createProduct_shouldSetCategory_whenCategoryIdGiven` testində bu mock istifadə olunur.

**`findProductOrThrow` niyə `ProductDTO` qaytarmır?**
Create və update üçün entity lazımdır, DTO-nu save etmək olmur.

**`deleteProduct`-dakı `findProductOrThrow(id)` nə üçündür?**
Bu sətir qoruyucudur: məhsul yoxdursa 404 atır. Bax [İki delete testi](#iki-delete-testi).

**Testdə `findById` haradadır? Service-də görmürəm.**
Repository-nin hazır metodudur (`JpaRepository`). Service-də `findProductOrThrow`-un içində çağırılır.

**Update testində `findById` yoxsa `getProductById`?**
`when(...)` yalnız mock-a, yəni repository-yə yazılır, ona görə `findById`. `getProductById` isə service-in metodudur.

**Delete testində olmayan obyekti necə silirik?**
Silmirik, testin bütün mənası budur. Test yoxlayır ki, service olmayan obyekti silməyə icazə vermir və 404 atır.

**`ProductRequestDTO.categoryId`: bu Product-ın id-sidir?**
Xeyr, Category-nin id-sidir: `{ "name": "Laptop", "price": 1500, "categoryId": 2 }` → "bu product-ı 2 nömrəli kateqoriyaya bağla".

**Request-də `categoryName` lazım deyil?**
Yox. id unikaldır, ad isə səhv yazıla bilər. `categoryName` Response-da var, çünki client-ə oxunaqlı ad göstərmək lazımdır.

**Client niyə öz id-sini göndərmir, amma categoryId göndərir? Niyə client-ə id veririk?**
Bax [id qaydaları](#id-qaydaları).

**ProductController: getById niyə DTO qaytarır?**
`getAll` də DTO qaytarır, sadəcə siyahı şəklində (`List<ProductResponseDTO>`). `getById` isə bir DTO qaytarır. Client-ə heç vaxt entity getmir.

**UserController: niyə `getUserById(id)` işləmirdi?**
Köhnə `getUserById` entity (`User`) qaytarırdı, controller isə `UserResponseDTO` gözləyirdi. İndi bütün public metodlar DTO qaytarır.

**UserController `create`: niyə xəta verirdi?**
Parametr `UserResponseDTO` idi, `UserRequestDTO` olmalı idi. `@Valid` də yox idi. Hər ikisi düzəldilib.

**Exception testlərində Act və Assert niyə birlikdədir, niyə `result` yoxdur?**
Metod exception atır, ona görə ortada `result` olmur. `ProductResponseDTO result = productService.getProductById(99L);` yazsan, test həmin sətirdə partlayıb dayanar. `assertThrows` Act-ı lambda kimi alır (`() -> ...`): "bunu işlət, atılan exception-u mən tutub növünü yoxlayaram." Lambda Act-dır, onu əhatə edən `assertThrows` isə Assert.

**`applyRequest` hələ də aydın deyil.**
Bax [applyRequest vs set/get](#applyrequest-vs-setget). CategoryService və ProductService set/get variantı ilə yazılıb, UserService isə `applyRequest` ilə. İkisi də düzgündür.

---

## 9. Açıq bug-lar və TODO

| # | Nə | Harada | Plan |
|---|---|---|---|
| ✅ 1 | `createProduct`/`updateProduct` **`categoryId`-ni nəzərə almırdı**. `applyRequest` set/get-ə çevriləndə (commit 9f31ddf) category hissəsi itmişdi | `ProductService` | Düzəldildi (`fix/product-category`): TDD ilə əvvəl 🔴 test, sonra `findCategoryOrThrow` + `setCategoryFromRequest`. `categoryId` yoxdursa kateqoriyasız, var amma DB-də yoxdursa 404 |
| 2 | Product `@GeneratedValue` strategiyasızdır (id-lər 50-lik bloklarla) | `Product` | İstəyə görə `IDENTITY` |
| ✅ 3 | `HelloController` artıq lazım deyil | `HelloController` | Silindi (PR #3) |
| ✅ 4 | İstifadə olunmayan `import jakarta.validation.Valid` | `CategoryService` | Silindi (`feature/logging`). Qısayol: Ctrl+Option+O (Optimize imports) |
| 5 | Password sahəsi (yalnız RequestDTO-da, BCrypt). Log-a heç vaxt düşməməlidir (bax [10](#10-logging)) | `User` | `feature/user-password` |
| 6 | README yoxdur | kök qovluq | CV versiyası ilə birlikdə |
| 7 | **N+1 problemi**: `GET /products` → 1 select products + **hər** product üçün ayrıca select categories. N product = 1+N sorğu (müsahibə sualı) | `ProductService.getAllProducts` | Sonra: `JOIN FETCH` və ya `@EntityGraph` |
| 8 | `GlobalExceptionHandler`-də 4 handler-də eyni `Map` qurma kodu təkrarlanır | `GlobalExceptionHandler` | `private` köməkçi metod: `buildError(status, error, message)` |
| 9 | `POST /products` **201 yox, 200** qaytarır (yeni resurs yaradılanda `201 Created` standartdır). Debugging D2-də görüldü | `ProductController.create` (Category/User-ı da yoxla) | `@ResponseStatus(HttpStatus.CREATED)` |

---

## 10. Logging

### Nədir, niyə lazımdır?

Proqram işləyərkən baş verənləri qeyd etmək: **vaxt + səviyyə + class + mesaj**. Production-da debugger qoşmaq olmur, gecə xəta olanda nə baş verdiyini bilməyin yeganə yolu log-lardır.

| | `System.out.println` | Logger (SLF4J) |
|---|---|---|
| Səviyyə | yoxdur | TRACE, DEBUG, INFO, WARN, ERROR |
| Söndürmək | kodu silmək lazımdır | `application.properties`-də bir sətir |
| Vaxt, thread, class | yoxdur | avtomatik |
| Hara yazılır | yalnız konsol | konsol + fayl + monitoring |
| Exception | yalnız mesaj | `log.error("...", ex)` → bütün stack trace |

- **SLF4J** = interfeys (kodda ona müraciət edirik). **Logback** = logları əslində yazan kitabxana. İkisi də `spring-boot-starter-web`-də var, dependency lazım deyil.
- Logging-dəki `DEBUG` (log səviyyəsi, kodda `log.debug`) ≠ debugging (IntelliJ-də breakpoint ilə kodu izləmək). Ortaq olan yalnız sözdür.

### Log sətrinin anatomiyası

```
2026-12-14T12:38:11.315+04:00  INFO 46015 --- [nio-8080-exec-2] c.m.demo_project.ProductService : Product created, id=402
```
| Hissə | Mənası |
|---|---|
| `2026-12-14T12:38:11.315+04:00` | vaxt (millisaniyəyə qədər) + saat qurşağı |
| `INFO` | səviyyə |
| `46015` | PID (prosesin nömrəsi) |
| `[nio-8080-exec-2]` | thread: `exec-N` = request-i emal edən thread; `restartedMain` = başlanğıc (DevTools) |
| `c.m.demo_project.ProductService` | logger = class adı, paketlər qısaldılır (`o.s` = `org.springframework`) |
| `Product created, id=402` | mesaj (`log.info(...)` ilə yazdığımız) |

`show-sql=true` ilə gələn `Hibernate: select ...` sətrində bunların heç biri yox idi, çünki onu `System.out` yazırdı.

### `@Slf4j`

Lombok annotasiyası. Compile zamanı class-a bu sətri əlavə edir:
```java
private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProductService.class);
```
- `static final`: class-ın bütün obyektləri bir logger işlədir, dəyişmir.
- `ProductService.class`: konsolda logger hissəsində class adı görünsün.
- Import: `lombok.extern.slf4j.Slf4j` (annotasiya Lombok-dan, `log` SLF4J-dən). `java.util.logging` YOX.
- Əlavə olunub: `ProductService`, `CategoryService`, `UserService`, `GlobalExceptionHandler`. **Controller-lərdə log yoxdur**: service-dəki kifayətdir, əks halda eyni hadisə iki dəfə yazılar.

### Səviyyələr: hansı nə vaxt?

Özünə sual ver: **"Bu sətri production-da hər gün görmək istəyərəmmi?"**

| Sual | Səviyyə | Bizdə |
|---|---|---|
| DB-də nəsə **dəyişdi**? | **INFO** | create, update, delete |
| Sadəcə **oxundu** / daxili addım? | **DEBUG** | getAll (`Found {} products`), getById |
| Problem var, amma idarə olunub (client-in səhvi)? | **WARN** | 400, 404 |
| Gözlənilməz, düzəltmək lazımdır (bizim bug)? | **ERROR** | 500 |

- 🧸 INFO = qəzetin **başlığı** (hamı üçün). DEBUG = developer-in **qaralama qeydləri** (problem axtaranda).
- GET gündə minlərlə dəfə çağırılır. INFO olsa, vacib sətirlər onların içində itər.

### Səviyyə = filtr

```
TRACE < DEBUG < INFO < WARN < ERROR
```
`logging.level...=INFO` → "INFO və **yuxarı** keçsin". `log.debug` INFO-dan aşağıdır → görünmür. `=DEBUG` → DEBUG da görünür.
**Kodu dəyişmədən**, bir ayarla log-ların miqdarını idarə etmək — `println`-dan əsas üstünlük budur.
Real həyat: prod-da INFO → müştəri şikayət edir → həmin paket üçün müvəqqəti DEBUG → problem tapılır → yenidən INFO.

### `{}` yer tutucusu

```java
log.info("Product deleted, id={}", id);   // id = 5 → "Product deleted, id=5"
log.info("Product {} moved to category {}", productId, categoryId);   // sıra ilə
```
- `id=` adi mətndir (oxuyan bilsin rəqəm nədir), `{}` = "bura dəyəri qoy".
- Niyə `"id=" + id` yox? `+` ilə mətn **həmişə** qurulur, səviyyə söndürülsə belə. `{}` ilə yalnız sətir çap olunanda.
- `size()` = siyahıda **neçə element** var (məhsulun ölçüsü yox).

### `log.error("Unexpected error", ex)`: niyə `{}` yoxdur? (müsahibə sualı)

Exception `{}` olmadan, **son arqument** kimi verilir. SLF4J onu `Throwable` kimi tanıyır və **bütün stack trace**-i çap edir (hansı fayl, hansı sətir). `{}` ilə versən, adi mətn kimi çap oluna bilər: yalnız mesaj, "harada" itə bilər.

> 🇬🇧 "Because I pass the exception as the last argument, without a placeholder. SLF4J then treats it as a Throwable and logs the full stack trace. With `{}` it could be printed as plain text, only the message, without the stack trace. If I also need a value, I combine both: `log.error("Failed for id={}", id, ex)`."

**Stack trace necə oxunur:** ilk `at` sətri = xətanın **baş verdiyi yer** (məs. `ProductService.java:103`, `convertToDTO`). Aşağıdakılar = ora necə gəlinib (Controller → `getProductById` → `convertToDTO`).

### Log harada yazılır?

| Log növü | Harada | Niyə |
|---|---|---|
| Uğur (create, update, delete) | iş görüləndən **sonra**, `return`-dən **əvvəl** | `findXOrThrow` exception atsa, log-a çatmır → yalan "deleted" yazılmır. `return`-dən sonra yazılan sətir isə heç vaxt işləmir (`unreachable statement`) |
| Handler 400 | `for`-dan sonra | log `errors`-u yazır, əvvəl map dolmalıdır |
| Handler 500 | **ən əvvəl** | hadisə artıq baş verib: "əvvəl qeyd et, sonra müştəriyə cavab ver" |

### create/update: sətri `saved` ilə parçalamaq

Köhnə sətir 3 işi birdən görürdü: save → çevir → return. Log-u save ilə çevirmə **arasına** qoymaq üçün parçaladıq. Məntiq dəyişmir.

| Əvvəl (1 sətir) | Sonra (3 sətir) |
|---|---|
| `return convertToDTO(productRepository.save(product));` | `Product saved = productRepository.save(product);` |
| | `log.info("Product created, id={}", saved.getId());` |
| | `return convertToDTO(saved);` |

- Niyə `saved.getId()`, `product.getId()` yox? `save`-dən **əvvəl** id `null`-dır. Sonra Hibernate çox vaxt eyni obyektə də yazır, amma qayda: **`save()`-in qaytardığı obyekti işlət**.
- Unit testdə `id=null` görünə bilər: `thenAnswer` gələn obyekti qaytarır, DB yoxdur, id verən yoxdur. Bu bug deyil.
- Eyni dəyişiklik: `updateProduct`, `createCategory`, `updateCategory`, `createUser`, `updateUser`. `getCategoryById` da `category` dəyişəni ilə parçalandı.

### Log-a id yaz, obyekt yazma (müsahibə qaydası)

| Nə loglanır | Lombok | Konsolda |
|---|---|---|
| `userRequest` (DTO) | `@Data` → `toString()` bütün sahələri çap edir | `UserRequestDTO(name=Aysel, email=aysel@mail.com)` ⚠️ **email sızır** (sonra parol da!) |
| `user` (entity) | yalnız `@Getter/@Setter`, `toString()` yoxdur | `User@1a2b3c` — faydasız |
| `saved.getId()` | — | `id=12` ✅ |

Parol, email, telefon, kart nömrəsi heç vaxt log-a düşməməlidir. Yoxlama: Cmd+Shift+F → **`log.`** (nöqtə ilə) + **File mask `*.java`** → hər sətirdə vergüldən sonrakına bax: "bu dəyər bir insan haqqında nəsə deyirmi?"

### `application.properties`

```properties
logging.level.com.movlud.demo_project=DEBUG
logging.level.org.hibernate.SQL=DEBUG
logging.file.name=logs/demo-project.log
logging.logback.rollingpolicy.max-file-size=10MB
logging.logback.rollingpolicy.max-history=7
spring.jpa.open-in-view=false
```
| Sətir | Nə edir |
|---|---|
| `logging.level.com.movlud.demo_project=DEBUG` | **Yalnız bizim paketdə** DEBUG və yuxarı. Spring-in öz paketləri INFO qalır (əks halda minlərlə sətir) |
| `logging.level.org.hibernate.SQL=DEBUG` | SQL-i logger ilə yazır (vaxt, səviyyə, fayla da). `spring.jpa.show-sql=true` silindi (o `System.out` idi). `format_sql=true` qalır → SQL başlıq sətrindən sonrakı sətirlərdə səliqəli gəlir |
| `logging.file.name` | Konsoldan **əlavə** fayla da yazır. Konsol tətbiq dayananda təmizlənir, fayl qalır. Real serverdə log fayldan oxunur |
| `max-file-size=10MB` | **Rolling**: fayl 10 MB olanda arxivə keçir, yenisi başlayır (disk dolmasın) |
| `max-history=7` | Son 7 günün arxivi saxlanılır, qalanı silinir |
| `spring.jpa.open-in-view=false` | **OSIV**: default olaraq DB bağlantısı request-in sonuna qədər (JSON yazılanda da) açıq qalır → bağlantılar tükənə bilər, gizli SQL sorğuları gedə bilər. Bizdə təhlükəsizdir: `Product.category` (`@ManyToOne`) dərhal yüklənir, `Category.products` DTO-da yoxdur. Başlanğıcdakı WARN yox oldu |

- `.gitignore`-a `logs/` əlavə olundu (⚠️ `logs/.` nöqtə ilə işləmir).
- Property adlarını heç kim əzbər bilmir: **anlayışı** bilirsən ("paket üçün səviyyə dəyişmək olar"), dəqiq adı sənəddən/AI-dan götürürsən. IntelliJ **CE**-də `application.properties` üçün avtomatik tamamlama yoxdur (Ultimate funksiyasıdır). Mac-də `Ctrl+Space` klaviatura dilini dəyişir → menyu: Code → Code Completion → Basic.

### dev / test / prod

| Mühit | Harada | Kim | Log səviyyəsi |
|---|---|---|---|
| **dev** | developer-in kompüteri (bizim layihə) | sən | DEBUG |
| **test / staging** | test serveri | testerlər | DEBUG və ya INFO |
| **prod** | real server | müştərilər | INFO və ya WARN |

Real layihədə hər mühitə ayrıca fayl: `application-dev.properties`, `application-prod.properties` (Spring **profile**). Bilmək kifayətdir.

### Müsahibə sualları (5)

| Sual | Qısa cavab |
|---|---|
| Niyə `println` yox, logger? | Səviyyə, kodu dəyişmədən söndürmək, vaxt/thread/class, fayla yazmaq, stack trace |
| SLF4J vs Logback? | SLF4J = interfeys (fasad), Logback = implementasiya. Kod yalnız SLF4J-ni tanıyır, implementasiyanı dəyişmək olar |
| Səviyyələr? | TRACE < DEBUG < INFO < WARN < ERROR; filtr kimi işləyir |
| Niyə `{}`? | Mətn yalnız çap olunanda qurulur + oxunaqlı |
| Exception necə loglanır? | `log.error("msg", ex)`: son arqument, `{}` yox → stack trace. **Bir yerdə** loglanır (handler-də), service-də `throw` edəndə yox |

---

## 11. Layihə faylları: nə nədir

| Nə | Bir cümlə ilə | 🧸 |
|---|---|---|
| **Maven** | Layihəni qurur: kitabxanaları yükləyir, compile edir, testləri işlədir, `.jar` yaradır | inşaat podratçısı |
| **`pom.xml`** | Maven-in **resepti**: layihənin adı, Java versiyası, dependency-lər | alış-veriş siyahısı + resept |
| **`mvnw`** / **`mvnw.cmd`** | **Maven Wrapper** (Mac/Linux / Windows): Maven quraşdırılmasa belə düzgün versiyanı özü yükləyib işlədir. Ona görə `./mvnw` yazırıq | özünlə gətirdiyin alət çantası |
| **`.mvn/`** | Wrapper-in ayarları (hansı Maven versiyası) | çantanın içindəki təlimat |
| **`target/`** | Maven-in **nəticə** qovluğu: `.class`, test hesabatları, `.jar`. Hər build-də yenidən yaranır | sobadan çıxan çörək |
| **`.gitignore`** | Git-ə: "bunları izləmə, GitHub-a göndərmə" (`target/`, `logs/`, `.idea/`) | "toxunma" yazısı |
| **`src/main`** / **`src/test`** | əsas kod / test kodu (test `.jar`-a düşmür) | |
| **`application.properties`** | tətbiqin ayarları: DB, port, log səviyyəsi | idarə paneli |
| **Real server (production)** | həqiqi istifadəçilər üçün işləyən kompüter (adətən bulud). IntelliJ yox, konsola baxan yox, yalnız log faylları | restoranın özü (sənin Mac-in ev mətbəxidir) |

### Build, Run, compile, test

| Nə | Nə edir | Nə vaxt |
|---|---|---|
| **Build Project** (IntelliJ, `Fn+Cmd+F9` / Build menyusu) | yalnız compile: `.java` → `.class`, işə salmır | kod səhvsizdirmi? |
| **Run** (`Ctrl+R`) | build + **işə salır** (Tomcat 8080) | Postman ilə yoxlamaq |
| `./mvnw compile` | Build ilə eyni, amma Maven ilə, terminalda | IntelliJ olmadan (server, CI) |
| `./mvnw test` | compile + testləri compile + **bütün testləri işlədir** | commit-dən əvvəl |

Maven zənciri: `compile → test → package`. Hər addım özündən əvvəlkiləri də edir.

### Niyə `target/`-i commit etmirik? (müsahibə sualı)

| Səbəb | İzah |
|---|---|
| Təkrardır | `.java` artıq git-dədir, `.class` eyni məlumatın ikinci nüsxəsidir |
| Böyük, binary | git fərqi göstərə bilmir, repo şişir |
| Hər kompüterdə fərqli | hər build-dən sonra **merge conflict** |
| Köhnəlir | build etməyi unutsan, kodla uyğun gəlməyən `.class` qalır |

🧸 Resepti dəftərdə saxlayırsan, çörəyi yox. Lazım olanda resept üzrə yenisini bişirirsən. `logs/` da eyni səbəbdən commit olunmur.

> 🇬🇧 "`target` contains generated files: compiled classes, test reports and the jar. They can always be rebuilt from source with Maven, so we keep only the source in git and add `target/` to `.gitignore`."

### `gh` və `brew`

| | Nədir |
|---|---|
| **brew** (Homebrew) | Mac üçün paket meneceri: proqramları terminaldan quraşdırır (`brew install gh`) |
| **gh** (GitHub CLI) | GitHub **saytının** işlərini terminaldan: `gh pr create`, `gh pr merge`. `git` isə kompüterdəki repo ilə işləyir (commit, branch, push) |

---

## 12. Debugging

### Nədir, niyə lazımdır?

| | Log | Debugger |
|---|---|---|
| Harada işləyir | prod-da da | yalnız local (IntelliJ) |
| Nə göstərir | yalnız yazdığın sətirləri | istənilən anda **hər** dəyişəni |
| Kodu dəyişmək lazımdır? | bəli, `log.xxx` yazmalısan | yox, breakpoint kifayətdir |
| Nə vaxt | prod xətası, keçmişdə nə baş verib | local-da təkrarlana bilən bug |

- **200 hələ düzgün nəticə demək deyil.** 200 yalnız "xəta atılmadı" deməkdir. Cavabda `price: null` ola bilər. Debugger dəyərin **harada** itdiyini göstərir.
- 🧸 Bağlama izləmə: bağlama hər məntəqədə skan olunur (anbar → yol → poçt). Breakpoint-ləri də mərhələ keçidlərinə qoyuruq: request gəldi → DB-yə yazıldı → DTO-ya çevrildi. Hansı məntəqədə itibsə, problem oradadır.
- Debugger yalnız **göstərir**, faylda heç nəyi dəyişmir. F2 (Set Value) dəyəri yalnız yaddaşda dəyişir.

### Qısayollar (Mac)

| Qısayol | Nə edir |
|---|---|
| ⌃D | Debug rejimində işə salır (⌃R = Run, breakpoint-də dayanmır) |
| ⌘F8 | breakpoint qoyur / silir (sətir nömrəsinin yanına klik də olar) |
| ⇧⌘F8 | bütün breakpoint-lər: silmək, şərt qoymaq, exception breakpoint |
| F8 | Step Over |
| F7 | Step Into |
| ⇧F8 | Step Out |
| ⌥⌘R | Resume |
| ⌥F8 | Evaluate Expression |
| F2 | Set Value (Variables panelində) |
| ⌘F2 | Stop |
| ⌘W | tab-ı bağlayır |
| ⌘⇧F | bütün layihədə axtarış |

F düymələri işləməsə, Fn ilə birlikdə bas.

### Addımlar xülasəsi: nə öyrəndik + niyə

🔴 işdə hər gün · 🟡 arabir · ⚪ nadir, bilmək kifayətdir

| # | Nə etdik | Nə öyrəndik | Niyə lazımdır | |
|---|---|---|---|---|
| D0 | `debug-practice` branch | təcrübəni ayrı branch-də edirik, sonra silirik | bug-ları `main`-ə düşmədən rahat qoymaq | 🔴 |
| D1 | `setName` sətrinə breakpoint; Run ilə Debug-ı müqayisə | breakpoint yalnız **Debug** (⌃D) rejimində işləyir | "dayanmır" problemi çox vaxt bundandır | 🔴 |
| D2 | Controller:33-dən Into → Over → Out → Resume | kodda addım-addım hərəkət etmək | bug-un hansı sətirdə olduğunu tapmaq | 🔴 |
| D3 | Watch: `product.getName()` null → "Test" | dəyişənin dəyərini addım-addım izləmək | "dəyər nə vaxt dəyişdi?" sualının cavabı | 🔴 |
| D4 | Frames: Controller frame-inə klik | kim kimi çağırıb (call stack) | "bu metodu kim çağırdı?" | 🟡 |
| D5 | **null id bug-ı**: xətanı təkrarladıq, stack trace-i oxuduq | trace-də kök səbəb və bizim sətrimiz | 500 → səbəbini tapmaq | 🔴 |
| D6 | **itən price bug-ı**: 52 / 55 / 112-yə breakpoint → 10 / 10 / null | breakpoint-i mərhələ keçidlərinə qoymaq | 200 gəlir, amma nəticə səhvdir | 🔴 |
| D7 | şərti breakpoint `id == 152L` (getById-də və loop-da) | yalnız lazım olan halda dayanmaq | 1000 elementli loop-da hər dəfə dayanmamaq | 🟡 |
| D8 | `productRepository.count()` save-dən əvvəl və sonra | işləyən proqramda ifadə hesablamaq | save DB-yə həqiqətən yazdımı? | 🟡 ⚠️ |
| D9 | exception breakpoint (yalnız nəzəriyyə) | exception atılan anda dayanmaq | throw-un harada olduğu bilinmirsə | ⚪ |
| D10 | test debugging | **edilmədi** | testin niyə uğursuz olduğunu görmək | 🟡 |
| D11 | — | **edilmədi** | | |
| D12 | təmizlik: Stop, breakpoint-ləri sil, `main`, branch sil | | təcrübənin izi qalmasın | 🔴 |

### Resume / Over / Into / Out

🧸 Breakpoint videonu pauzaya qoymaq kimidir.

| Düymə | Qısayol | Nə edir | 🧸 Video | Nə vaxt |
|---|---|---|---|---|
| Step Over | F8 | sətri icra edir, metodun içinə girmir | növbəti kadr | metodun içi maraqlı deyil |
| Step Into | F7 | çağırılan metodun içinə girir | səhnəni yaxından izləmək | bug o metodun içində ola bilər |
| Step Out | ⇧F8 | metodun qalanını icra edir, çağırana qayıdır | səhnədən çıxmaq | səhv metoda girmisən |
| Resume | ⌥⌘R | növbəti breakpoint-ə qədər davam edir, yoxdursa sona qədər | play | burada iş bitdi |

- Metodun **son sətrində** F8 bassan, IntelliJ Spring-in faylına (çağırana) keçir. Bu normaldır, ⌥⌘R bas.
- Spring və JDK class-larında F7 yox, F8 işlət.

### Breakpoint haraya qoyulur?

Nümunə: `POST /products` sorğusunu izləmək.
① ⌘⇧F ilə `createProduct` axtar → ProductController-də `return productService.createProduct(request);`
② Niyə məhz bu sətir:
- giriş nöqtəsidir;
- metodda yeganə sətirdir;
- bu anda request artıq DTO-ya çevrilib və `@Valid` yoxlamasını keçib;
- F7 ilə Service-ə buradan keçilir.

③ Metodun **imza** sətrinə (`public ... create(...)`) qoyma: o, method breakpoint olur və proqramı yavaşladır.

| Vəziyyət | Breakpoint haraya |
|---|---|
| problemin harada olduğunu bilmirəm | controller-in giriş sətri, sonra F7 |
| konkret metoddan şübhələnirəm | həmin metodun ilk sətri |
| stack trace var | trace-dəki ilk `com.movlud` sətri |
| exception-un haradan atıldığı bilinmir | exception breakpoint (⇧⌘F8) ⚪ |
| dəyər yolda itir | mərhələ keçidləri (request → saved → dto) |

Sətrin nömrəsini yox, **məzmununu** yadda saxla: kod dəyişəndə nömrə sürüşür.

### Debugger məni başqa fayla atdı

Narahat olma: debugger yalnız göstərir, heç nəyi dəyişmir.

| İstəyirəm | Et |
|---|---|
| proqram davam etsin | ⌥⌘R |
| tab bağlansın | ⌘W |
| hər şey sıfırdan başlasın | ⌘F2 → ⌘W → ⌃D |

### Bug-lar (adları məzmununa görə)

| Bug | Necə qoyduq | Simptom | Necə tapdıq | |
|---|---|---|---|---|
| **null id bug-ı** (köhnə "Bug 2") | `setCategoryFromRequest`-dən `if (categoryId != null)` silindi | categoryId olmadan POST → **500** | stack trace (D5) | 🔴 |
| **itən price bug-ı** (köhnə "Bug 1") | `convertToDTO`-da `dto.setPrice(...)` şərhə alındı | **200**, amma `price: null` | mərhələ breakpoint-ləri (D6) | 🔴 |
| **`.get()` bug-ı** (köhnə "Bug 3") | `findProductOrThrow`-da `.orElseThrow(...)` → `.get()` | olmayan id → 404 əvəzinə **500** (`NoSuchElementException`) | edilmədi | 🟡 |

Qayda: 500 gəlirsə, stack trace-i oxu. 200 gəlir, amma data səhvdirsə, breakpoint qoy.

### Stack trace oxumaq (müsahibə sualı)

null id bug-ında baş verən zəncir:
```
findById(null)
 → Spring Data: Assert.notNull → IllegalArgumentException
 → Spring onu InvalidDataAccessApiUsageException-a çevirir (exception translation)
 → GlobalExceptionHandler catch-all → 500 + ERROR log (stack trace ilə)
```

| Trace-də | Mənası |
|---|---|
| ən üst sətir | exception-un tipi və mesajı |
| `Caused by:` | **kök səbəb** |
| ilk `com.movlud...` sətri | bizim kod: ProductService:89 |
| sonra 96 → 53 → Controller:33 | çağıranlar zənciri (Frames ilə eynidir; icra aşağıdan yuxarı gedir) |
| `... N common frames omitted` | yuxarıdakı sətirlərin təkrarıdır, yenidən yazılmayıb |
| sonda `WARN ... Resolved [...]` | Spring-in öz log-udur, bizimki deyil |

Əsl səhv **:96**-dadır (null yoxlanmadan ötürülür), :89-da yox. **Exception-un atıldığı yer ≠ səhvin olduğu yer.**

### Müsahibə qeydləri

| Sual | Qısa cavab |
|---|---|
| Run ilə Debug-ın fərqi? | Debug-da debugger JVM-ə qoşulur, breakpoint-lər işləyir |
| Step Over vs Step Into? | Over metodu bütöv icra edir, Into onun içinə girir |
| Niyə id-lər 52, 102, 152... kimi 50-50 artır? | `@GeneratedValue`-da strategiya yoxdur → Hibernate sequence-dan **50-lik blok** götürür (`allocationSize = 50`). Restart olanda blokun istifadə olunmayan hissəsi itir. Bu bug deyil. Ardıcıl id lazımdırsa `IDENTITY` (bax [9](#9-açıq-bug-lar-və-todo), #2) |
| Exception translation nədir? | Spring DB/JPA exception-larını öz `DataAccessException` ailəsinə çevirir. Belə olanda kod konkret DB-dən asılı qalmır |
| Log, yoxsa debugger? | prod → log; local-da təkrarlana bilən bug → debugger |
| Exception-un atıldığı sətir həmişə səhvin yeridirmi? | Yox. null id bug-ında exception :89-da atılır, səhv isə :96-dadır |

### Yenidən baxılacaq

| Nə | Niyə |
|---|---|
| D8: `count()` | save-in DB-yə yazdığını sübut etməyin mənası hələ tam aydın deyil |
| D10: test debugging | edilmədi. Ssenari: `dto.setPrice`-ı şərhə al → `updateProduct` testi `expected 150.0 but was null` verir → testdə assert sətrinə breakpoint qoy → testi Debug ilə işlət → F7 |
| D11 | edilmədi |
| Real bacarıq | senior role-play-də gizli bug tiketləri ilə möhkəmləndirəcəyik |
