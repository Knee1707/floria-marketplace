<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head><title>Đăng ký - Floria</title></head>
<body>
<div class="row justify-content-center">
  <div class="col-md-8 col-lg-7">
    <h3 class="mb-1">Đăng ký tài khoản</h3>
    <p class="text-muted mb-4">Bạn muốn đăng ký với tư cách nào?</p>
    <div class="row g-3">
      <div class="col-md-6">
        <a href="${pageContext.request.contextPath}/auth/register/customer" class="text-decoration-none">
          <div class="card h-100 shadow-sm border-2 reg-choice">
            <div class="card-body text-center py-5">
              <div style="font-size:2.5rem">🛍️</div>
              <h5 class="mt-2 mb-1">Khách hàng</h5>
              <p class="text-muted mb-0 small">Mua hoa, theo dõi đơn hàng, đánh giá sản phẩm</p>
            </div>
          </div>
        </a>
      </div>
      <div class="col-md-6">
        <a href="${pageContext.request.contextPath}/auth/register/seller" class="text-decoration-none">
          <div class="card h-100 shadow-sm border-2 reg-choice">
            <div class="card-body text-center py-5">
              <div style="font-size:2.5rem">🏪</div>
              <h5 class="mt-2 mb-1">Người bán</h5>
              <p class="text-muted mb-0 small">Mở cửa hàng, đăng và bán sản phẩm của bạn</p>
            </div>
          </div>
        </a>
      </div>
    </div>
    <p class="text-center mt-4 mb-0"><small>Đã có tài khoản? <a href="${pageContext.request.contextPath}/auth/login">Đăng nhập</a></small></p>
  </div>
</div>
<style>
  .reg-choice{transition:all .15s ease;cursor:pointer}
  .reg-choice:hover{border-color:var(--color-brand,#c2185b);transform:translateY(-2px)}
  a:hover .reg-choice h5{color:var(--color-brand,#c2185b)}
</style>
</body>
</html>
