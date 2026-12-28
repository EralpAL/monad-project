# Monad · Hasta ve personel yönetimi

Java 21, Spring Boot ve Vaadin ile hazırlanmış Türkçe bir web uygulaması. Hasta ve personel kayıtlarını filtreleyebilir, bilgileri düzenleyebilir, atamaları yönetebilir ve görev ekleyebilirsiniz.

Bir hasta aynı anda tek bir personele atanabilir. Bir personel birden fazla hastayı takip edebilir. Atamayı kaldırmak iki tarafın da kaydını korur.

## Yerel demo

JDK 21 ve ilk kurulum için internet bağlantısı gerekir. Maven Wrapper projeye dahildir.

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux ve macOS**

```sh
sh ./mvnw spring-boot:run
```

[Uygulamayı açın](http://127.0.0.1:8080). Giriş ekranından bir demo hesabı seçin veya `user` / `123` ile giriş yapın. Demo yalnızca yerel bilgisayarda dinler. H2 bellekte çalışır ve her başlatmada kurgu verilerle sıfırlanır.

**İlk deneme** — Atamalar ekranında Ada Demo’nun hastalarını açın. İpek Örnek’i başka bir personele atamayı deneyin. Uygulama mevcut atamayı korur. Atamayı kaldırdıktan sonra yeni personeli seçip tekrar deneyin.

## Oracle ile yerel geliştirme

`oracle` profili mevcut şemaya bağlanır. Tabloları otomatik oluşturmaz. Yalnızca test verisi içeren bir geliştirme şeması kullanın. Aşağıdaki değişkenleri çalıştırdığınız sürece aktarın.

| Değişken | Değer |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `oracle` |
| `ORACLE_URL` | JDBC adresi, örneğin `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| `ORACLE_USER` | Şema kullanıcısı |
| `ORACLE_PASSWORD` | Veritabanı parolası |
| `MONAD_ADMIN_PASSWORD` | Yerel `admin` hesabı için ayrı bir parola |

Aynı başlatma komutunu kullanın. Oracle profilinde örnek hesaplarla giriş kapalıdır. Parolaları kaynak koduna veya Git’e eklemeyin.

Hasta ve personel ekranları `HASTA_DCA`, `PERSONAL`, `HASTAPERSONELERALP` tablolarını ve `HASTAPERSONELERALP_SEQ` dizisini kullanır. Hasta tablosundaki `"id"`, `"name"`, `"surname"`, `"tc"` sütunları küçük harflidir. Atama tablosunda `HASTA_ID` için benzersizlik kısıtı önerilir. Görevler için ayrıca `TASK` tablosu ve Hibernate’in görev dizisi gerekir.

## Testler

```powershell
.\mvnw.cmd test
```

Linux ve macOS için `sh ./mvnw test` kullanın. Mimari kurallar ve H2 üzerindeki atama senaryoları GitHub Actions ile her gönderimde ve çekme isteğinde çalışır. Ayrı PostgreSQL entegrasyon testleri Docker gerektirir.

## Kullanım sınırları

Bu sürüm yerel geliştirme ve tanıtım içindir. Kimlik numaraları listelerde maskelenir, düzenleme ekranında tam görünür. Oturum açan kullanıcılar kayıtları düzenleyebilir. Gerçek hasta verileri için rol ve kayıt bazlı erişim, işlem denetimi ve üretim kimlik doğrulaması ayrıca yapılandırılmalıdır. Vaadin üretim modunda geliştirme giriş ekranı devre dışıdır.

[Lisans](LICENSE.md)
