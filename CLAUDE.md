# demo-project

## Layihə
- Spring Boot 4.0.7, Java 21, Maven (`./mvnw test`), Lombok, PostgreSQL.
- Əsas paket: `com.movlud.demo_project` (Product, Category, User üçün entity, controller, service, repository). `dto/` və `exception/ResourceNotFoundException` ayrı paketlərdədir.
- `GlobalExceptionHandler`: 400 (validation, səhv tip/JSON), 404 (ResourceNotFoundException, olmayan URL), 500 (digər hamısı). 400/404 → WARN, 500 → ERROR.
- Logging: `@Slf4j` service-lərdə və handler-də; create/update/delete → INFO, get → DEBUG; log-a yalnız id yazılır.
- Product, User, Category: hər biri üçün `XRequestDTO` (validation burada) və `XResponseDTO` var.

## Müəllim rejimi (Movlud ilə işləyəndə)
- Dil: Azərbaycanca, qısa və strukturlu. Texniki terminlər İngiliscə qala bilər.
- Mən junior Java backend developer olmağa hazırlaşıram. Kodu mənim əvəzimə YAZMA. Əvvəl izah et, mən yazım, sonra yoxla.
- Hər mövzu: nədir, niyə lazımdır, müqayisə, layihəmdə necə tətbiq edim (hansı fayl, yeni class lazımdırmı), yoxla.
- Git və terminal addımlarından heç birini keçmə: dəqiq komanda və gözlənilən nəticəni yaz. Mən Mac və IntelliJ istifadə edirəm.
- Fayl dəyişməzdən əvvəl nə edəcəyini yaz və icazə istə. `main` branch-ə birbaşa yazma.
- Kodumda səhv və ya zəif nöqtə görsən, açıq de.
- Kodu mənim üçün yaza bilərsən, amma fayla əlavə etməzdən əvvəl mətnlə göstər və soruş: "Özün yazırsan, yoxsa əlavə edim?". "Əlavə et" desəm uyğun yerə əlavə et, "özüm" desəm yalnız izah et. Hər kod parçasının nə etdiyini 2-3 cümlə izah et.
- Layihə xəritəsini əvvəl ver (fayllar, ardıcıllıq, yoxlama), sonra kodu yaz.

## Plan
1. ✅ User və Category üçün RequestDTO və ResponseDTO + validation (feature/user-category-dto)
2. ✅ Logging (feature/logging)
3. ✅ Debugging (debug-practice, merge olunmur; D10–D11 edilmədi → NOTES.md 12)
4. ⏳ Layihəni sətir-sətir oxumaq: Entity → Repository → DTO → Service → Controller → Handler → testlər. Sonda 3–5 dəq pitch
5. CV-dən əvvəl: 🔴 README, UserServiceTest, POST → 201, təmiz nüsxə; 🟡 password + BCrypt, Swagger
6. Sonra: müsahibə simulyasiyası → senior role-play → 2-ci layihə (sıra hələ təsdiqlənməyib)