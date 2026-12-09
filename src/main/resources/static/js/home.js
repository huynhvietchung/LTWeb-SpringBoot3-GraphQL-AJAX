var QUERY_CATEGORIES = 'query { categories { id name images } }';

var QUERY_PRODUCTS_PRICE_ASC =
    'query { productsOrderByPriceAsc { id title quantity description price images category { id name } } }';

var QUERY_PRODUCTS_BY_CATEGORY =
    'query($categoryId: ID!) { productsByCategory(categoryId: $categoryId) { id title quantity description price images category { id name } } }';

function renderProductCards(products) {
    var grid = $('#homeProductGrid');
    grid.empty();
    $('#productCountBadge').text((products ? products.length : 0) + ' sản phẩm');

    if (!products || products.length === 0) {
        grid.append('<div class="col-12"><div class="alert alert-light border text-center py-4 text-muted mb-0">Không có sản phẩm nào trong danh mục này.</div></div>');
        return;
    }

    var cards = [];
    for (var i = 0; i < products.length; i++) {
        var p = products[i];
        var imgUrl = p.images || ('https://placehold.co/300x200/e2e8f0/475569?text=' + encodeURIComponent(p.title));
        var cateName = (p.category && p.category.name) ? p.category.name : 'Chưa phân loại';

        cards.push('<div class="col-sm-6 col-lg-4">');
        cards.push('<div class="card h-100 border-0 shadow-sm">');
        cards.push('<img src="' + escapeHtml(imgUrl) + '" class="card-img-top" style="height:190px;object-fit:cover;" alt="product">');
        cards.push('<div class="card-body d-flex flex-column">');
        cards.push('<div class="d-flex justify-content-between align-items-center mb-2">');
        cards.push('<span class="badge bg-info text-dark">' + escapeHtml(cateName) + '</span>');
        cards.push('<span class="badge bg-light text-secondary border">SL: ' + p.quantity + '</span>');
        cards.push('</div>');
        cards.push('<h6 class="card-title fw-bold mb-1">' + escapeHtml(p.title) + '</h6>');
        cards.push('<p class="card-text text-muted small flex-grow-1 mb-3">' + escapeHtml(p.description || '') + '</p>');
        cards.push('<div class="d-flex justify-content-between align-items-center pt-2 border-top">');
        cards.push('<span class="small text-muted">Giá bán:</span>');
        cards.push('<span class="fs-5 fw-bold text-danger">' + formatVnd(p.price) + '</span>');
        cards.push('</div>');
        cards.push('</div></div></div>');
    }
    grid.append(cards.join(''));
}

function loadAllProductsSortedByPriceAsc() {
    $('#currentViewTitle').html('<i class="fa-solid fa-arrow-up-wide-short text-primary me-2"></i>Tất cả sản phẩm (Giá từ thấp đến cao)');
    graphqlRequest(QUERY_PRODUCTS_PRICE_ASC, {}, function (data) {
        renderProductCards(data.productsOrderByPriceAsc);
    });
}

function loadProductsByCategory(categoryId, categoryName) {
    $('#currentViewTitle').html('<i class="fa-solid fa-tag text-success me-2"></i>Sản phẩm thuộc danh mục: ' + escapeHtml(categoryName));
    graphqlRequest(QUERY_PRODUCTS_BY_CATEGORY, { categoryId: categoryId }, function (data) {
        renderProductCards(data.productsByCategory);
    });
}

function loadCategoryFilters() {
    graphqlRequest(QUERY_CATEGORIES, {}, function (data) {
        var container = $('#categoryFilterButtons');
        container.empty();
        container.append('<button type="button" class="btn btn-sm btn-primary filter-cate-btn" data-id="">'
            + '<i class="fa-solid fa-arrow-up-1-9 me-1"></i>Tất cả (Giá thấp → cao)</button>');

        var list = data.categories || [];
        for (var i = 0; i < list.length; i++) {
            var c = list[i];
            container.append('<button type="button" class="btn btn-sm btn-outline-primary filter-cate-btn" '
                + 'data-id="' + c.id + '" data-name="' + escapeHtml(c.name) + '">'
                + escapeHtml(c.name) + '</button>');
        }
    });
}

$(document).ready(function () {
    loadCategoryFilters();
    loadAllProductsSortedByPriceAsc();

    $(document).on('click', '.filter-cate-btn', function () {
        $('.filter-cate-btn').removeClass('btn-primary').addClass('btn-outline-primary');
        $(this).removeClass('btn-outline-primary').addClass('btn-primary');

        var cateId = $(this).attr('data-id');
        var cateName = $(this).attr('data-name');
        if (!cateId) {
            loadAllProductsSortedByPriceAsc();
        } else {
            loadProductsByCategory(cateId, cateName);
        }
    });
});
