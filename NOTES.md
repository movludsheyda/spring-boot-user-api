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

Ortaq: `GlobalExceptionHandler` (400, 404), `exception/ResourceNotFoundException`.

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

| Annotasiya | Yoxlayır |
|---|---|
| `@NotBlank` | null, "" və "   " ola bilməz |
| `@Size(min, max)` | Uzunluq |
| `@NotNull` | null ola bilməz (rəqəmlər üçün) |
| `@Positive` | > 0 |
| `@Email` | Format. ⚠️ null-u keçərli sayır, ona görə yanında `@NotBlank` lazımdır |

- `@Valid` **yalnız Controller-də** işləyir (`@Valid @RequestBody ...`).
- Validation annotasiyaları **RequestDTO**-da olur, entity-də yox.

| Status | Nə vaxt | Kim |
|---|---|---|
| **400** | Validation xətası | `MethodArgumentNotValidException` → `GlobalExceptionHandler` |
| **404** | Obyekt tapılmadı | `ResourceNotFoundException` → `GlobalExceptionHandler` |
| **500** | Tutulmayan xəta (məs. adi `RuntimeException`) | Spring default |

`@RestControllerAdvice`: "bu class bütün REST controller-lərdən gələn exception-ları tutur".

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
| 4 | İstifadə olunmayan `import jakarta.validation.Valid` | `CategoryService` | Ctrl+Option+O (Optimize imports) |
| 5 | Password sahəsi (yalnız RequestDTO-da, BCrypt) | `User` | `feature/user-password` |
| 6 | README yoxdur | kök qovluq | CV versiyası ilə birlikdə |
