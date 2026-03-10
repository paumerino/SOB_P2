$(document).ready(function() {
    loadModels();
});

// Funció principal per carregar la llista
function loadModels() {
    // 1. Obtenim el context path (per si canvia el nom del projecte)
    var pathPrefix = (typeof contextPath !== 'undefined') ? contextPath : '';
    
    // 2. URL base de l'API
    // Assegura't que coincideix amb el teu @Path de la classe Java (Homework1 o Homework2)
    var apiUrl = "http://localhost:8080/Homework1/webresources/rest/api/v1/model";

    // 3. Capturem els valors dels desplegables
    var selectedCapability = $('#capability-filter').val();
    var selectedProvider = $('#provider-filter').val();

    // 4. Creem l'objecte de paràmetres per enviar al servidor
    var queryParams = {};

    // Només afegim el paràmetre si l'usuari ha seleccionat alguna cosa (no està buit)
    if (selectedCapability) {
        queryParams.capability = selectedCapability; // El teu backend ha d'esperar @QueryParam("capability")
    }
    if (selectedProvider) {
        queryParams.provider = selectedProvider;     // El teu backend ha d'esperar @QueryParam("provider")
    }

    console.log("Enviant petició amb filtres:", queryParams);

    // PREPARAR CABECERA DE AUTORIZACIÓN
    var headers = {};
    var token = sessionStorage.getItem('apiToken');
    if (token) {
        headers["Authorization"] = "Basic " + token;
    }

    $.ajax({
        url: apiUrl,
        type: "GET",
        headers: headers,
        data: queryParams, // jQuery converteix això automàticament a ?capability=xyz&provider=abc
        dataType: "json",
        //xhrFields: { withCredentials: true },
        success: function(models) {
            console.log('Models filtrats rebuts:', models);
            renderModelList(models);
        },
        error: function(xhr, status, error) {
            console.error("Error obtenint els models:", status, error);
            $('#models-container').html('<div class="col-12 text-center text-danger"><p>Error carregant els models o no s\'han trobat resultats.</p></div>');
        }
    });
}

// Funció per pintar les targetes al contenidor principal
function renderModelList(models) {
    const container = $('#models-container'); 
    container.empty();

    if (!models || models.length === 0) {
        container.html('<div class="col-12 text-center"><p>No se han encontrado modelos.</p></div>');
        return;
    }

    models.forEach(function(model) {
        // --- CANVI PRINCIPAL: Ruta correcta al fitxer JPG ---
        var logoSrc = '/resources/img/ai-model.jpg'; 
        
        // Icona de candau si és privat
        var privateIcon = model.isPrivate ? '<span title="Model Privat" style="cursor:help; font-size: 1.2rem;">🔒</span>' : '';

        // Estils CSS per a la imatge perquè es vegi bé dins el quadrat
        // object-fit: contain assegura que es vegi tota la imatge sense deformar-se
        const imgStyle = "width: 48px; height: 48px; margin-right: 15px; border-radius: 8px; object-fit: contain; background-color: #f8f9fa; border: 1px solid #eee; padding: 4px;";

        var cardHtml = `
            <div class="col-12 col-md-6 col-lg-4 mb-4">
                <div class="card h-100 model-card shadow-sm" onclick="openModelModal(${model.id})" style="cursor: pointer; transition: transform 0.2s;">
                    <div class="card-body d-flex flex-column">
                        <div class="d-flex align-items-center mb-3">
                            <img src="${logoSrc}" alt="Logo AI" style="${imgStyle}" onerror="this.src='https://via.placeholder.com/48';">
                            
                            <h5 class="card-title mb-0 font-weight-bold text-dark text-truncate">${model.name}</h5>
                            <div class="ml-auto pl-2">${privateIcon}</div>
                        </div>

                        <p class="card-text text-muted flex-grow-1" style="font-size: 0.95rem; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden;">
                            ${model.description}
                        </p>

                        <div class="mt-3">
                             <span class="badge badge-pill badge-primary" style="background-color: #e7f5ff; color: #007bff; border: 1px solid #007bff; font-weight: 600; padding: 6px 12px;">
                                ${model.capabilities}
                            </span>
                        </div>
                    </div>
                </div>
            </div>
        `;

        container.append(cardHtml);
    });
}

// Funció per obrir la modal amb els detalls
function openModelModal(modelId) {
    // PREPARAR CABECERA DE AUTORIZACIÓN TAMBIÉN AQUÍ
    var headers = {};
    var token = sessionStorage.getItem('apiToken');
    if (token) {
        headers["Authorization"] = "Basic " + token;
    }
    
    $.ajax({
        // Assegura't que el teu backend suporta aquesta crida individual
        url: "http://localhost:8080/Homework1/webresources/rest/api/v1/model/" + modelId,
        type: "GET",
        headers: headers,
        dataType: "json",
        //xhrFields: { withCredentials: true },
        success: function(model) {
            console.log('Detall model rebut', model);

            // --- CANVI PRINCIPAL: Ruta correcta al fitxer JPG també al modal ---
            var logoSrc = '/resources/img/ai-model.jpg';
            
            // Estils per la imatge del modal (una mica més gran)
            const imgStyleModal = "width: 72px; height: 72px; margin-right: 20px; border-radius: 12px; object-fit: contain; background-color: #f8f9fa; border: 1px solid #eee; padding: 5px;";

            // Processar capacitats (si venen separades per comes)
            var capsArray = model.capabilities ? model.capabilities.split(',') : []; 
            var capabilitiesHtml = '';
            capsArray.forEach(cap => {
                 capabilitiesHtml += `<span class="badge mr-2 p-2 mb-2" style="border: 1px solid #ddd; border-radius: 15px; color: #333; background-color: #f8f9fa; font-weight: 500;">${cap.trim()}</span>`;
            });

            // Formatejar números grans (com el context length)
            const contextLengthFormatted = model.contextLength ? model.contextLength.toLocaleString() : 'N/A';

            var modalContent = `
                <div class="modal-header-custom mb-4 pb-3 border-bottom">
                    <div class="d-flex align-items-start">
                        <img src="${logoSrc}" alt="Logo AI" style="${imgStyleModal}" onerror="this.src='https://via.placeholder.com/72';">
                        <div>
                            <h2 style="margin: 0; font-size: 2rem; font-weight: 800; color: #333;">
                                ${model.name} 
                            </h2>
                            <div class="mt-2">
                                 <span style="font-size: 0.85em; border: 1px solid #ccc; border-radius: 6px; padding: 3px 8px; color: #666; background: #f9f9f9;">
                                    Version: <strong>${model.version}</strong>
                                </span>
                                <span class="text-muted ml-2">
                                     &bull; Updated: ${model.lastUpdate}
                                </span>
                            </div>
                            <p class="text-muted mt-2 mb-0" style="font-size: 1.1rem;">
                                Provider: <strong style="color: #007bff;">${model.provider}</strong>
                            </p>
                        </div>
                    </div>
                </div>

                <div class="modal-description mb-5">
                    <h4 class="mb-3 font-weight-bold">Description</h4>
                    <p class="text-dark" style="font-size: 1.05rem; line-height: 1.7;">${model.description}</p>
                    
                    <div class="capabilities-container mt-4">
                        <h6 class="text-muted mb-2 font-weight-bold text-uppercase" style="font-size: 0.8rem; letter-spacing: 1px;">Key Capabilities</h6>
                        <div class="d-flex flex-wrap">
                            ${capabilitiesHtml}
                        </div>
                    </div>
                </div>

                <div class="modal-specs p-4" style="background-color: #f8f9fa; border-radius: 12px;">
                    <h4 class="mb-4 font-weight-bold">Model Specifications</h4>
                    <div class="row">
                        <div class="col-md-6">
                            <table class="table table-borderless table-sm mb-0">
                                <tbody>
                                    <tr><td class="text-muted py-2">Context Length</td><td class="text-right font-weight-bold py-2" style="font-family: monospace; font-size: 1.1rem;">${contextLengthFormatted}</td></tr>
                                    <tr><td class="text-muted py-2">Training Data</td><td class="text-right font-weight-bold py-2">${model.trainingData}</td></tr>
                                    <tr><td class="text-muted py-2">Quality Index</td><td class="text-right font-weight-bold py-2">${model.qualityIndex}</td></tr>
                                    <tr><td class="text-muted py-2">License</td><td class="text-right font-weight-bold py-2">${model.license}</td></tr>
                                </tbody>
                            </table>
                        </div>
                        <div class="col-md-6">
                             <table class="table table-borderless table-sm mb-0">
                                <tbody>
                                    <tr><td class="text-muted py-2">Input Type</td><td class="text-right font-weight-bold py-2">${model.inputType}</td></tr>
                                    <tr><td class="text-muted py-2">Output Type</td><td class="text-right font-weight-bold py-2">${model.outputType}</td></tr>
                                    <tr><td class="text-muted py-2" style="vertical-align: top;">Languages</td><td class="text-right font-weight-bold py-2">${model.languages}</td></tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            `;

            $('#modal-body-detail').html(modalContent);
            $('#detailModal').fadeIn();
        },
        error: function(xhr) {
            if (xhr.status === 401 || xhr.status === 403) {
                // Ahora sí saltará este error si no estamos logueados o la credencial está mal
                 if (typeof Swal !== 'undefined') {
                    Swal.fire('Accés denegat', 'Aquest model és privat. Inicia sessió per veure\'l.', 'warning');
                } else {
                    alert('Model privat. Inicia sessió.');
                }
            } else {
                console.error("Error", xhr);
            }
        }
    });
}

function closeDetailModal() {
    $('#detailModal').fadeOut();
}

// Tancar modal si es clica fora
$(window).click(function(event) {
    if (event.target.id === 'detailModal') {
        closeDetailModal();
    }
    if (event.target.id === 'loginModal') {
        closeLoginModal();
    }
});