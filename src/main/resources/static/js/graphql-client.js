function graphqlRequest(query, variables, onSuccess, onError) {
    $.ajax({
        url: contextPath + '/graphql',
        type: 'POST',
        contentType: 'application/json',
        dataType: 'json',
        data: JSON.stringify({
            query: query,
            variables: variables || {}
        }),
        success: function (response) {
            if (response.errors && response.errors.length > 0) {
                var errMsg = response.errors.map(function (e) { return e.message; }).join('; ');
                if (typeof onError === 'function') {
                    onError(errMsg);
                } else {
                    showAlert(errMsg, 'danger');
                }
                return;
            }
            if (typeof onSuccess === 'function') {
                onSuccess(response.data);
            }
        },
        error: function (xhr) {
            var msg = 'Lỗi kết nối GraphQL API (' + xhr.status + ')';
            if (typeof onError === 'function') {
                onError(msg);
            } else {
                showAlert(msg, 'danger');
            }
        }
    });
}

function showAlert(message, type) {
    var box = $('#alertBox');
    if (!box.length) return;
    var html = '<div class="alert alert-' + (type || 'info') + ' alert-dismissible fade show shadow-sm" role="alert">'
        + escapeHtml(message)
        + '<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>';
    box.html(html);
}

function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

function formatVnd(price) {
    if (price === null || price === undefined) return '0 ₫';
    return Number(price).toLocaleString('vi-VN') + ' ₫';
}
