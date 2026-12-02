<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<html>
<head><title>VNPAY (demo) - Floria</title></head>
<body>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<div class="row justify-content-center">
  <div class="col-md-6 col-lg-5">
    <div class="card shadow-sm">
      <div class="card-header text-white text-center fw-bold" style="background:#004a99">
        CỔNG THANH TOÁN VNPAY <span class="badge bg-warning text-dark">DEMO</span>
      </div>
      <div class="card-body text-center">
        <p class="text-muted mb-1">Quét mã QR bằng ứng dụng ngân hàng để thanh toán</p>

        <%-- Mã QR giả lập (cổng demo, không phát sinh giao dịch thật) --%>
        <div class="d-inline-block p-3 border rounded my-2" style="background:#fff">
          <svg width="180" height="180" viewBox="0 0 29 29" shape-rendering="crispEdges" role="img" aria-label="QR demo">
            <rect width="29" height="29" fill="#fff"/>
            <path fill="#111" d="M0 0h7v7h-7z M2 2h3v3h-3z M22 0h7v7h-7z M24 2h3v3h-3z M0 22h7v7h-7z M2 24h3v3h-3z
              M9 0h1v1h-1z M11 1h1v1h-1z M13 0h1v1h-1z M15 2h1v1h-1z M17 0h1v1h-1z M19 1h1v1h-1z
              M9 2h1v1h-1z M12 3h1v1h-1z M16 4h1v1h-1z M18 2h1v1h-1z M20 3h1v1h-1z
              M9 4h1v1h-1z M11 5h1v1h-1z M14 5h1v1h-1z M17 5h1v1h-1z M19 4h1v1h-1z
              M0 9h1v1h-1z M2 11h1v1h-1z M4 9h1v1h-1z M6 10h1v1h-1z M8 9h1v1h-1z
              M10 9h1v1h-1z M12 10h1v1h-1z M14 9h1v1h-1z M16 11h1v1h-1z M18 9h1v1h-1z M20 10h1v1h-1z
              M22 9h1v1h-1z M24 10h1v1h-1z M26 9h1v1h-1z M28 11h1v1h-1z
              M9 12h1v1h-1z M11 13h1v1h-1z M13 12h1v1h-1z M15 14h1v1h-1z M17 12h1v1h-1z M19 13h1v1h-1z M21 12h1v1h-1z M23 13h1v1h-1z M25 12h1v1h-1z M27 14h1v1h-1z
              M9 16h1v1h-1z M12 17h1v1h-1z M15 16h1v1h-1z M18 17h1v1h-1z M21 16h1v1h-1z M24 17h1v1h-1z M27 16h1v1h-1z
              M9 19h1v1h-1z M11 20h1v1h-1z M14 19h1v1h-1z M17 20h1v1h-1z M20 19h1v1h-1z M23 20h1v1h-1z M26 19h1v1h-1z
              M22 22h1v1h-1z M24 23h1v1h-1z M26 22h1v1h-1z M28 24h1v1h-1z
              M22 25h1v1h-1z M25 26h1v1h-1z M28 27h1v1h-1z M23 27h1v1h-1z M26 25h1v1h-1z"/>
          </svg>
        </div>

        <div class="text-start small bg-light rounded p-3 mt-2">
          <div class="d-flex justify-content-between"><span class="text-muted">Mã đơn</span><b>${ref}</b></div>
          <div class="d-flex justify-content-between"><span class="text-muted">Số tiền</span>
            <b class="text-danger"><fmt:formatNumber value="${amount}" type="number"/> đ</b></div>
          <div class="d-flex justify-content-between"><span class="text-muted">Nhà cung cấp</span><b>Floria</b></div>
        </div>

        <div class="d-grid gap-2 mt-3">
          <a class="btn btn-success" href="${ctx}/checkout/vnpay-sandbox/pay?ref=${ref}&amount=${amount.toBigInteger()}&result=success">
            Đã thanh toán thành công
          </a>
          <a class="btn btn-outline-secondary" href="${ctx}/checkout/vnpay-sandbox/pay?ref=${ref}&amount=${amount.toBigInteger()}&result=cancel">
            Huỷ giao dịch
          </a>
        </div>
        <p class="text-muted mt-3 mb-0" style="font-size:.75rem">
          Đây là cổng VNPAY giả lập cho mục đích demo. Khi cấu hình TMN code &amp; hash secret sandbox thật
          trong <code>secrets.yml</code>, hệ thống sẽ chuyển sang cổng VNPAY thật.
        </p>
      </div>
    </div>
  </div>
</div>
</body>
</html>
