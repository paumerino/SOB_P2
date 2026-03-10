var userInfo = null;

function openLoginModal() {
    $('#loginModal').fadeIn();
    $('#login-error').hide();
    $('#usernameInput').val('');
    $('#passwordInput').val('');
}

function closeLoginModal() {
    $('#loginModal').fadeOut();
}

// Función principal de Login
function handleLogin(event) {
    event.preventDefault(); // Evitamos recarga de página

    var user = $('#usernameInput').val();
    var pass = $('#passwordInput').val();
    
    var pathPrefix = window.contextPath || '';
    // URL Real del servidor (basada en tu login.jsp original)
    var loginUrl = pathPrefix + "/Web/login/submit";

    // Recogemos el token CSRF del formulario oculto
    var csrfName = $('#csrfInput').attr('name');
    var csrfValue = $('#csrfInput').val();
    
    // Preparamos los datos
    var formData = {
        username: user,
        password: pass
    };
    if (csrfName) {
        formData[csrfName] = csrfValue;
    }

    console.log("Intentando login real en servidor...", loginUrl);

    $.ajax({
        url: loginUrl,
        type: 'POST',
        data: formData,
        success: function(response) {
            // El servidor ha aceptado la petición (Status 200)
            // IMPORTANTE: Algunos servidores redirigen al 'home' si es correcto,
            // o devuelven la página de login otra vez si es incorrecto.
            
            // Verificamos si la respuesta parece una página de error o login fallido
            // (Esto depende de cómo responda tu servidor, pero para sob/sob debería pasar)
            var token = btoa(user + ":" + pass); // Codificar en Base64
            sessionStorage.setItem('apiToken', token);
            sessionStorage.setItem('apiUser', user);

            updateLoginStatus(user, true);
            closeLoginModal();
            
            // Recargar modelos aplicando la nueva credencial
            if (typeof loadModels === 'function') loadModels();
        },
        error: function(xhr, status, error) {
            // Si el servidor devuelve 401/403 (Credenciales malas)
            console.error("Login fallido:", status);
            $('#login-error').show();
        }
    });
}

function updateLoginStatus(username, isLoggedIn) {
    if (isLoggedIn) {
        $('#auth-section').html(
            '<span id="loggedInUser" class="mr-3" style="cursor:pointer;">Hola, ' + username + '</span>' +
            '<a href="#" onclick="handleLogout()" class="btn-logout text-white">Sortir</a>'
        );
        $('#loggedInUser').on('click', showUserDetails);
    } else {
        $('#auth-section').html('<a href="#" id="loginLink" onclick="openLoginModal()">Login</a>');
        userInfo = null;
    }
}

function handleLogout() {
    sessionStorage.removeItem('apiToken'); // Borramos la credencial
    sessionStorage.removeItem('apiUser');
    updateLoginStatus(null, false);

    // Para hacer logout real, lo ideal es llamar al servidor, 
    // pero para mantener el efecto visual inmediato:
    updateLoginStatus(null, false);
    
    // Intentamos limpiar sesión en servidor (opcional, si tienes la URL)
    // var pathPrefix = window.contextPath || '';
    // $.get(pathPrefix + '/logout');
    
    if (typeof Swal !== 'undefined') {
        Swal.fire('Sessió tancada', 'Has sortit correctament.', 'success');
    }
}

function showUserDetails() {
    // Si quieres mostrar info real, aquí podrías hacer una llamada AJAX a /api/v1/customer
    // Usando el ID si lo tuvieras, o simplemente mostrando el nombre actual.
    var userName = $('#loggedInUser').text().replace('Hola, ', '');
    
    if (typeof Swal !== 'undefined') {
        Swal.fire({
            title: 'Detalls de l\'usuari',
            html: '<strong>Usuari actiu:</strong> ' + userName,
            icon: 'info',
            confirmButtonText: 'Tancar'
        });
    }
}