var currentCatePage = 0;

var QUERY_CATEGORIES_PAGE =
    'query($keyword: String, $page: Int, $size: Int) { '
    + 'categoriesPage(keyword: $keyword, page: $page, size: $size) { '
    + 'content { id name images } page size totalElements totalPages } }';

var MUTATION_CREATE_CATEGORY =
    'mutation($input: CategoryInput!) { createCategory(input: $input) { id name images } }';

var MUTATION_UPDATE_CATEGORY =
    'mutation($id: ID!, $input: CategoryInput!) { updateCategory(id: $id, input: $input) { id name images } }';

var MUTATION_DELETE_CATEGORY =
    'mutation($id: ID!) { deleteCategory(id: $id) }';

function loadCategoriesPage(page) {
    currentCatePage = page || 0;
    var keyword = $('#cateKeyword').val().trim();
    var size = parseInt($('#catePageSize').val(), 10) || 5;

    graphqlRequest(QUERY_CATEGORIES_PAGE, { keyword: keyword, page: currentCatePage, size: size }, function (data) {
        var pageData = data.categoriesPage;
        renderCategoryRows(pageData.content);
        renderCategoryPagination(pageData);
    });
}

function renderCategoryRows(items) {
    var tbody = $('#cateTableBody');
    tbody.empty();
    if (!items || items.length === 0) {
        tbody.append('<tr><td colspan="4" class="text-center py-4 text-muted">Không tìm thấy Category nào.</td></tr>');
        return;
    }

    var rows = [];
    for (var i = 0; i < items.length; i++) {
        var c = items[i];
        var imgHtml = c.images
            ? '<img src="' + escapeHtml(c.images) + '" style="width:52px;height:52px;object-fit:cover;" class="rounded border" alt="icon">'
            : '<span class="badge bg-secondary">No Icon</span>';

        rows.push('<tr>');
        rows.push('<td class="ps-3 fw-semibold">' + c.id + '</td>');
        rows.push('<td>' + imgHtml + '</td>');
        rows.push('<td class="fw-semibold">' + escapeHtml(c.name) + '</td>');
        rows.push('<td class="text-end pe-3">'
            + '<button type="button" class="btn btn-sm btn-outline-warning me-1 btn-edit-cate" '
            + 'data-id="' + c.id + '" data-name="' + escapeHtml(c.name) + '" data-images="' + escapeHtml(c.images || '') + '">'
            + '<i class="fa-solid fa-pen-to-square"></i></button>'
            + '<button type="button" class="btn btn-sm btn-outline-danger btn-del-cate" data-id="' + c.id + '">'
            + '<i class="fa-solid fa-trash"></i></button>'
            + '</td>');
        rows.push('</tr>');
    }
    tbody.append(rows.join(''));
}

function renderCategoryPagination(pageData) {
    $('#catePageInfo').text('Trang ' + (pageData.totalPages === 0 ? 0 : pageData.page + 1)
        + ' / ' + pageData.totalPages + ' (Tổng: ' + pageData.totalElements + ' danh mục)');

    var ul = $('#catePagination');
    ul.empty();
    if (pageData.totalPages <= 1) return;

    var prevDisabled = pageData.page <= 0 ? ' disabled' : '';
    ul.append('<li class="page-item' + prevDisabled + '"><a class="page-link cate-page-link" href="#" data-page="' + (pageData.page - 1) + '">Trước</a></li>');

    for (var i = 0; i < pageData.totalPages; i++) {
        var active = i === pageData.page ? ' active' : '';
        ul.append('<li class="page-item' + active + '"><a class="page-link cate-page-link" href="#" data-page="' + i + '">' + (i + 1) + '</a></li>');
    }

    var nextDisabled = pageData.page >= pageData.totalPages - 1 ? ' disabled' : '';
    ul.append('<li class="page-item' + nextDisabled + '"><a class="page-link cate-page-link" href="#" data-page="' + (pageData.page + 1) + '">Sau</a></li>');
}

function openCreateCategoryModal() {
    $('#cateId').val('');
    $('#cateName').val('');
    $('#cateImages').val('');
    $('#categoryModalTitle').text('Thêm mới Category');
    bootstrap.Modal.getOrCreateInstance(document.getElementById('categoryModal')).show();
}

$(document).ready(function () {
    loadCategoriesPage(0);

    $('#btnSearchCate').on('click', function () {
        loadCategoriesPage(0);
    });

    $('#cateKeyword').on('keypress', function (e) {
        if (e.which === 13) loadCategoriesPage(0);
    });

    $('#catePageSize').on('change', function () {
        loadCategoriesPage(0);
    });

    $(document).on('click', '.cate-page-link', function (e) {
        e.preventDefault();
        var target = parseInt($(this).attr('data-page'), 10);
        if (!isNaN(target) && target >= 0) {
            loadCategoriesPage(target);
        }
    });

    $(document).on('click', '.btn-edit-cate', function () {
        var btn = $(this);
        $('#cateId').val(btn.attr('data-id'));
        $('#cateName').val(btn.attr('data-name'));
        $('#cateImages').val(btn.attr('data-images'));
        $('#categoryModalTitle').text('Cập nhật Category #' + btn.attr('data-id'));
        bootstrap.Modal.getOrCreateInstance(document.getElementById('categoryModal')).show();
    });

    $('#categoryForm').on('submit', function (e) {
        e.preventDefault();
        var id = $('#cateId').val();
        var input = {
            name: $('#cateName').val().trim(),
            images: $('#cateImages').val().trim() || null
        };

        if (!id) {
            graphqlRequest(MUTATION_CREATE_CATEGORY, { input: input }, function () {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('categoryModal')).hide();
                showAlert('Thêm Category thành công qua GraphQL!', 'success');
                loadCategoriesPage(0);
            });
        } else {
            graphqlRequest(MUTATION_UPDATE_CATEGORY, { id: id, input: input }, function () {
                bootstrap.Modal.getOrCreateInstance(document.getElementById('categoryModal')).hide();
                showAlert('Cập nhật Category thành công qua GraphQL!', 'success');
                loadCategoriesPage(currentCatePage);
            });
        }
    });

    $(document).on('click', '.btn-del-cate', function () {
        var id = $(this).attr('data-id');
        if (confirm('Xóa Category ID = ' + id + ' (cùng các Product thuộc danh mục này)?')) {
            graphqlRequest(MUTATION_DELETE_CATEGORY, { id: id }, function () {
                showAlert('Đã xóa Category ID = ' + id, 'success');
                loadCategoriesPage(0);
            });
        }
    });
});
