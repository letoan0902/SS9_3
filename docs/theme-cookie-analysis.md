# BAI PHAN TICH: LUU LIGHT/DARK MODE BANG COOKIE

## 1. Bai toan
Phong Marketing yeu cau website ghi nho giao dien `Light/Dark Mode` trong it nhat `30 ngay`.
Du lieu phai duoc luu tren may cua nguoi dung, de hom sau mo lai trinh duyet hoac bat lai may tinh thi giao dien van duoc giu nguyen.

## 2. Chon cong cu: Cookie hay Session?

### Lua chon dung: Cookie
Can dung `Cookie` vi:

- Cookie duoc luu tren trinh duyet cua client.
- Cookie co the cau hinh thoi gian song cu the bang `Max-Age` hoac `Expires`.
- Trinh duyet tu dong gui lai cookie trong cac request tiep theo.
- Phu hop voi bai toan luu cau hinh nho, don gian, can ton tai sau khi dong trinh duyet.

### Tai sao khong dung Session?
Khong nen dung `Session` vi:

- Session thuong duoc luu o phia server va gan voi `session id`.
- Neu nguoi dung dong trinh duyet, session co the ket thuc hoac mat hieu luc tuy cau hinh.
- Session khong phu hop cho yeu cau "nho toi thieu 30 ngay tren may client".
- Session khong phai co che luu cau hinh ben vung tren thiet bi cua nguoi dung.

Ket luan:
De bai yeu cau "ghi du lieu truc tiep xuong may cua khach" va "nho 30 ngay", vi vay `Cookie` la dap an dung, `Session` la khong phu hop.

## 3. Bay du lieu XSS va cach chan

### Rui ro
Neu cookie co the bi JavaScript doc duoc, hacker co the chen ma XSS nhu:

```html
<script>
  console.log(document.cookie);
</script>
```

Khi do, ke gian co the doc hoac tim cach loi dung du lieu cau hinh.

### Cach chan
Can bat co `HttpOnly` cho cookie:

- `HttpOnly=true` se ngan JavaScript truy cap cookie thong qua `document.cookie`.
- Nhu vay, doan script XSS khong doc duoc cookie theme.

Nen ket hop them:

- `Secure=true` trong moi truong HTTPS de cookie chi di qua ket noi bao mat.
- `SameSite=Lax` hoac `Strict` de giam rui ro request cheo trang.
- Kiem tra whitelist gia tri cookie tren server, chi chap nhan `light` hoac `dark`.

Luu y:
`HttpOnly` khong "xoa" XSS. No chi ngan JavaScript doc cookie. Van can validate dau vao va render an toan o view.

## 4. Phan tich I/O cho 2 API

### API 1: `POST /change-theme`

#### Input
- Request parameter: `theme`
- Gia tri hop le: `light` hoac `dark`

#### Xu ly
- Kiem tra gia tri gui len.
- Neu khong hop le thi dua ve mac dinh `light`.
- Tao cookie `theme`.
- Dat thoi gian song `30 ngay`.
- Bat `HttpOnly`.
- Nen bat them `SameSite=Lax`.
- Neu dang chay HTTPS thi nen bat `Secure=true`.

#### Output
- Response chua header `Set-Cookie`.
- Sau do client luu cookie lai va tu dong gui len trong nhung request sau.

Vi du:

```http
Set-Cookie: theme=dark; Max-Age=2592000; Path=/; HttpOnly; SameSite=Lax
```

`2592000` giay = `30 ngay`.

### API 2: `GET /`

#### Input
- Request tu trinh duyet.
- Trinh duyet tu dong gui cookie `theme` neu da tung luu.

#### Xu ly
- Doc cookie `theme` tu request.
- Validate lai gia tri chi trong tap `light/dark`.
- Dua gia tri an toan vao `Model`.

#### Output
- Render trang chu voi giao dien phu hop:
  - `dark` -> giao dien toi
  - `light` -> giao dien sang

## 5. Thiet ke giai phap

### Luong xu ly
1. Nguoi dung bam chuyen theme.
2. Frontend gui `POST /change-theme` kem `theme=dark` hoac `theme=light`.
3. Server tao cookie ben vung trong 30 ngay.
4. Trinh duyet luu cookie tren may client.
5. Moi lan vao `GET /`, browser tu dong gui cookie.
6. Server doc cookie, kiem tra an toan, dua vao `Model`, roi render giao dien dung theme.

### Quy tac an toan
- Khong tin truc tiep gia tri cookie tu client.
- Chi chap nhan `dark`; moi gia tri con lai tra ve `light`.
- Khong cho JavaScript doc cookie theme bang `HttpOnly`.

## 6. Ket luan

- Cong nghe can dung: `Cookie`.
- Khong dung `Session` vi khong dap ung yeu cau luu tren may client trong 30 ngay.
- Cach chan XSS doc cookie: bat `HttpOnly`.
- Nen bo sung `Secure` va `SameSite`, dong thoi validate gia tri cookie o server.
- Controller mau se trien khai theo dung thiet ke nay.
