var currentProdPage = 0;

var QUERY_ALL_CATEGORIES = 'query { categories { id name } }';

var QUERY_PRODUCTS_PAGE =
    'query($keyword: String, $categoryId: ID, $page: Int, $size: Int) { '
    + 'productsPage(keyword: $keyword, categoryId: $categoryId, page: $page, size: $size) { '
    + 'content { id title quantity description price images category { id name } } '
    + 'page size totalElements totalPages } }';

var MUTATION_CREATE_PRODUCT =
    'mutation($input: ProductInput!) { createProduct(input: $input) { id title price } }';

var MUTATION_UPDATE_PRODUCT =
    'mutation($id: ID!, $input: ProductInput!) { updateProduct(id: $id, input: $input) { id title price } }';

var MUTATION_DELETE_PRODUCT =
    'mutation($id: ID!) { deleteProduct(id: $id) }';

function loadCategoryDropdowns(callback) {
    graphqlRequest(QUERY_ALL_CATEGORIES, {}, function (data) {
        var list = data.categories || [];
        var filterSel = $('#prodFilterCategory');
        var currentFilter = filterSel.val();
        filterSel.empty().append('<option value="">-- Tất cả Category --</option>');

        var modalSel = $('#prodCategoryId');
        modalSel.empty();

        for (var i = 0; i < list.length; i++) {
            var opt = '<option value="' + list[i].id + '">' + escapeHtml(list[i].name) + '</option>';
            filterSel.append(opt);
            modalSel.append(opt);
        }
        if (currentFilter) filterSel.val(currentFilter);
        if (typeof callback === 'function') callback();
    });
}

function loadProductsPage(page) {
    currentProdPage = page || 0;
    var keyword = $('#prodKeyword').val().trim();
    var categoryId = $('#prodFilterCategory').val() || null;
    var size = parseInt($('#prodPageSize').val(), 10) || 5;

    graphqlRequest(QUERY_PRODUCTS_PAGE, {
        keyword: keyword,
        categoryId: categoryId,
        page: currentProdPage,
        size: size
    }, function (data) {
        var pageData = data.productsPage;
        renderProductRows(pageData.content);
        renderProductPagination(pageData);
    });
}

function renderProductRows(items) {
    var tbody = $('#prodTableBody');
    tbody.empty();
    if (!items || items.length === 0) {
        tbody.append('<tr><td colspan="7" class="text-center py-4 text-muted">Không tìm thấy Product nào.</td></tr>');
        return;
    }

    var rows = [];
    for (var i = 0; i < items.length; i++) {
        var p = items[i];
        var imgHtml = p.images
            ? '<img src="' + escapeHtml(p.images) + '" style="width:60px;height:44px;object-fit:cover;" class="rounded border" alt="prod">'
            : '<span class="badge bg-secondary">No Image</span>';
        var cateName = (p.category && p.category.name) ? p.category.name : 'N/A';
        var cateId = (p.category && p.category.id) ? p.category.id : '';

        rows.push('<tr>');
        rows.push('<td class="ps-3 fw-semibold">' + p.id + '</td>');
        rows.push('<td>' + imgHtml + '</td>');
        rows.push('<td><div class="fw-semibold">' + escapeHtml(p.title) + '</div><div class="small text-muted">' + escapeHtml(p.description || '') + '</div></td>');
        rows.push('<td><span class="badge bg-info text-dark">' + escapeHtml(cateName) + '</span></td>');
        rows.push('<td class="fw-bold text-danger">' + formatVnd(p.price) + '</td>');
        rows.push('<td>' + p.quantity + '</td>');
        rows.push('<td class="text-end pe-3">'
            + '<button type="button" class="btn btn-sm btn-outline-warning me-1 btn-edit-prod" '
            + 'data-id="' + p.id + '" '
            + 'data-title="' + escapeHtml(p.title) + '" '
            + 'data-cate="' + cateId + '" '
            + 'data-price="' + p.price + '" '
            + 'data-qty="' + p.quantity + '" '
            + 'data-images="' + escapeHtml(p.images || '') + '" '
            + 'data-desc="' + escapeHtml(p.description || '') + '">'
            + '<i class="fa-solid fa-pen-to-square"></i></button>'
            + '<button type="button" class="btn btn-sm btn-outline-danger btn-del-prod" data-id="' + p.id + '">'
            + '<i class="fa-solid fa-trash"></i></button>'
            + '</td>');
        rows.push('</tr>');
    }
    tbody.append(rows.join(''));
}

function renderProductPagination(pageData) {
    $('#prodPageInfo').text('Trang ' + (pageData.totalPages === 0 ? 0 : pageData.page + 1)
        + ' / ' + pageData.totalPages + ' (Tổng: ' + pageData.totalElements + ' sản phẩm)');

    var ul = $('#prodPagination');
    ul.empty();
    if (pageData.totalPages <= 1) return;

    var prevDisabled = pageData.page <= 0 ? ' disabled' : '';
    ul.append('<li class="page-item' + prevDisabled + '"><a class="page-link prod-page-link" href="#" data-page="' + (pageData.page - 1) + '">Trước</a></li>');

    for (var i = 0; i < pageData.totalPages; i++) {
        var active = i === pageData.page ? ' active' : '';
        ul.append('<li class="page-item' + active + '"><a class="page-link prod-page-link" href="#" data-page="' + i + '">' + (i + 1) + '</a></li>');
    }

    var nextDisabled = pageData.page >= pageData.totalPages - 1 ? ' disabled' : '';
    ul.append('<li class="page-item' + nextDisabled + '"><a class="page-link prod-page-link" href="#" data-page="' + (pageData.page + 1) + '">Sau</a></li>');
}

function openCreateProductModal() {
    loadCategoryDropdowns(function () {
        $('#prodId').val('');
        $('#prodTitle').val('');
        $('#prodPrice').val('');
        $('#prodQuantity').val('10');
        $('#prodImages').val('');
        $('#prodDescription').val('');
        $('#productModalTitle').text('Thêm mới Product');
        bootstrap.Modal.getOrCreateInstance(document.getElementById('productModal')).show();
    });
}

$(document).ready(function () {
    loadCategoryDropdowns();
    loadProductsPage(0);

    $('#btnSearchProd').on('click', function () {
        loadProductsPage(0);
    });

    $('#prodKeyword').on('keypress', function (e) {
        if (e.which === 13) loadProductsPage(0);
    });

    $('#prodFilterCategory, #prodPageSize').on('change', function () {
        loadProductsPage(0);
    });

    $(document).on('click', '.prod-page-link', function (e) {
        e.preventDefault();
        var target = parseInt($(this).attr('data-page'), 10);
        if (!isNaN(target) && target >= 0) {
            loadProductsPage(target);
        }
    });

    $(document).on('click', '.btn-edit-prod', function () {
        var btn = $(this);
        loadCategoryDropdowns(function () {
            $('#prodId').val(btn.attr('data-id'));
            $('#prodTitle').val(btn.attr('data-title'));
            $('#prodCategoryId').val(btn.attr('data-cate'));
            $('#prodPrice').val(btn.attr('data-price'));
            $('#prodQuantity').val(btn.attr('data-qty'));
            $('#prodImages').val(btn.attr('data-images'));
            $('#prodDescription').val(btn.attr('data-desc'));
            $('#productModalTitle').text('Cập nhật Product #' + btn.attr('data-id'));
            bootstrap.Modal.getOrCreateInstance(document.getElementById('productModal')).show();
        });
    });

    $('#productForm').on('submit', function (e) {
        e.preventDefault();
        var id = $('#prodId').val();
        var input = {
            title: $('#prodTitle').val().trim(),
            categoryId: $('#prodCategoryId').val(),
            price: parseFloat($('#prodPrice').val()),
            quantity: parseInt($('#prodQuantity').val(), 10),
            images: $('#prodImages').val().trim() || null,
            description: $('#prodDescription').val().trim() || ''
        };

        if (!id) {
            graphqlRequest(MUTATION_CREATE_PRODUCT, { input: input }, function () {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('productModal')).hide();
                showAlert('Thêm Product thành công qua GraphQL!', 'success');
                loadProductsPage(0);
            });
        } else {
            graphqlRequest(MUTATION_UPDATE_PRODUCT, { id: id, input: input }, function () {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('productModal')).hide();
                showAlert('Cập nhật Product thành công qua GraphQL!', 'success');
                loadProductsPage(currentProdPage);
            });
        }
    });

    $(document).on('click', '.btn-del-prod', function () {
        var id = $(this).attr('data-id');
        if (confirm('Bạn có chắc chắn muốn xóa Product ID = ' + id + ' không?')) {
            graphqlRequest(MUTATION_DELETE_PRODUCT, { id: id }, function () {
                showAlert('Đã xóa Product ID = ' + id, 'success');
                loadProductsPage(0);
            });
        }
    });
});
