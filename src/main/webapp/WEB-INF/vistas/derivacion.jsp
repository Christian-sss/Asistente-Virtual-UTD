<%@ page pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Cargo, expediente y derivación"/>
<c:set var="menu" value="derivacion"/>
<%@ include file="fragmentos/cabecera.jspf" %>

<div class="encabezado-pagina">
    <div class="container">
        <h1><i class="bi bi-inboxes"></i> Cargo, expediente y seguimiento</h1>
        <p class="text-secondary mb-0">Qué conservar al presentar tu trámite, cómo se identifica tu expediente y a qué oficina acudir si tu consulta no es de la UTD.</p>
    </div>
</div>

<div class="container mt-4">
    <div class="row g-4">
        <div class="col-lg-7">
            <div class="card tarjeta mb-4">
                <div class="card-body">
                    <h2 class="h5 titulo-seccion"><i class="bi bi-receipt"></i> El cargo de recepción</h2>
                    <p class="mb-2">Al presentar tu expediente en mesa de partes recibirás el <strong>cargo</strong>: una copia de tu solicitud
                        con el sello, la fecha y la hora de recepción, y el número de expediente.</p>
                    <ul class="small mb-0">
                        <li>Es la <strong>prueba de que presentaste</strong> tu trámite y desde cuándo corre el plazo de atención.</li>
                        <li>Consérvalo hasta que el trámite concluya; lo necesitarás para cualquier consulta o reclamo.</li>
                        <li>Revisa que el sello, la fecha y el número de folios sean correctos antes de retirarte de la ventanilla.</li>
                    </ul>
                </div>
            </div>

            <div class="card tarjeta mb-4" id="seguimiento">
                <div class="card-body">
                    <h2 class="h5 titulo-seccion"><i class="bi bi-signpost-split"></i> Seguimiento de tu expediente</h2>
                    <p class="mb-2">La UTD asigna a cada trámite un <strong>número de expediente de siete dígitos</strong>, que figura en tu cargo.
                        Ingrésalo junto con tu DNI para ver en qué oficina está tu trámite.</p>
                    <form class="row g-2 align-items-end" method="post" action="${ctx}/derivacion#seguimiento" autocomplete="off">
                        <input type="hidden" name="_csrf" value="${csrf}">
                        <div class="col-sm-5">
                            <label class="form-label small" for="expediente">Número de expediente</label>
                            <input class="form-control" id="expediente" name="expediente" inputmode="numeric" maxlength="7" required
                                   value="<c:out value='${expediente}'/>" placeholder="0123456">
                        </div>
                        <div class="col-sm-4">
                            <label class="form-label small" for="dni">DNI del solicitante</label>
                            <input class="form-control" id="dni" name="dni" inputmode="numeric" maxlength="8" required placeholder="8 dígitos">
                        </div>
                        <div class="col-sm-3 d-grid"><button class="btn btn-primary"><i class="bi bi-search"></i> Consultar</button></div>
                    </form>
                    <c:if test="${not empty errorSeguimiento}">
                        <div class="alert alert-warning small mt-3 mb-0"><c:out value="${errorSeguimiento}"/></div>
                    </c:if>
                    <c:if test="${not empty seguimiento}">
                        <div class="border rounded p-3 mt-3">
                            <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                                <div>
                                    <h3 class="h6 mb-0">Expediente <c:out value="${seguimiento.numero}"/></h3>
                                    <p class="small text-secondary mb-0"><c:out value="${seguimiento.tramite}"/>
                                        <c:if test="${not empty seguimiento.plazoReferencial}"> &middot; plazo TUPA: <c:out value="${seguimiento.plazoReferencial}"/></c:if></p>
                                </div>
                                <span class="badge text-bg-${colorEstado[seguimiento.estadoActual]}"><c:out value="${seguimiento.estadoActualTexto}"/></span>
                            </div>
                            <ul class="linea-tiempo">
                                <c:forEach var="m" items="${seguimiento.movimientos}" varStatus="st">
                                    <li class="${st.last ? 'actual' : ''}">
                                        <span class="punto text-bg-${colorEstado[m.estado]}"></span>
                                        <div class="flex-grow-1">
                                            <strong><c:out value="${m.estadoTexto}"/></strong>
                                            <c:if test="${not empty m.dependencia}"><div class="small text-secondary"><c:out value="${m.dependencia}"/></div></c:if>
                                            <c:if test="${not empty m.detalle}"><div class="small"><c:out value="${m.detalle}"/></div></c:if>
                                        </div>
                                        <span class="small text-secondary text-nowrap"><c:out value="${m.fechaTexto}"/></span>
                                    </li>
                                </c:forEach>
                                <c:forEach var="p" items="${seguimiento.estadosPendientes}">
                                    <li class="pendiente">
                                        <span class="punto"></span>
                                        <div class="flex-grow-1 text-secondary"><c:out value="${p}"/></div>
                                        <span class="small text-secondary">pendiente</span>
                                    </li>
                                </c:forEach>
                            </ul>
                            <c:if test="${seguimiento.observado}">
                                <div class="alert alert-warning small mt-2 mb-0"><i class="bi bi-exclamation-triangle"></i>
                                    Tu expediente tiene una observación: subsánala en el plazo indicado para que el trámite continúe.</div>
                            </c:if>
                        </div>
                    </c:if>
                </div>
            </div>

            <div class="card tarjeta mb-4" id="donde-consultar">
                <div class="card-body">
                    <h2 class="h5 titulo-seccion"><i class="bi bi-question-circle"></i> ¿Dónde consultar con más detalle?</h2>
                    <p class="small text-secondary">Para dudas sobre tu caso, acude o comunícate con estos canales. Ten a mano tu número de expediente.</p>
                    <c:if test="${not empty oficinaSeguimiento}">
                        <div class="border border-primary rounded p-3 mb-3">
                            <span class="badge text-bg-primary mb-1">Oficina que atiende tu trámite</span>
                            <c:set var="dep" value="${oficinaSeguimiento}"/>
                            <%@ include file="fragmentos/contacto-dependencia.jspf" %>
                        </div>
                    </c:if>
                    <c:if test="${not empty dependenciaUtd}">
                        <div class="border rounded p-3 ${expedienteEnUtd ? 'border-primary' : ''}">
                            <span class="badge text-bg-success mb-1">Ventanilla de la UTD</span>
                            <c:if test="${expedienteEnUtd}"><span class="badge text-bg-primary mb-1">Tu expediente está aquí</span></c:if>
                            <c:set var="dep" value="${dependenciaUtd}"/>
                            <%@ include file="fragmentos/contacto-dependencia.jspf" %>
                            <p class="small text-secondary mt-2 mb-0">Lleva tu cargo y tu DNI.</p>
                        </div>
                    </c:if>
                    <p class="small text-secondary mt-3 mb-0">¿Tu consulta es de otra oficina? Usa <a href="#derivar">¿A qué oficina debo ir?</a></p>
                </div>
            </div>

            <div class="card tarjeta mb-4">
                <div class="card-body">
                    <h2 class="h5 titulo-seccion"><i class="bi bi-signpost-2"></i> Estados de seguimiento</h2>
                    <div class="table-responsive">
                        <table class="table table-sm small mb-0">
                            <tbody>
                            <tr><td><span class="badge text-bg-secondary">Recibido</span></td><td>La UTD registró tu expediente y te entregó el cargo con su número.</td></tr>
                            <tr><td><span class="badge text-bg-info">Derivado</span></td><td>El expediente fue enviado a la oficina responsable de atenderlo.</td></tr>
                            <tr><td><span class="badge text-bg-primary">En trámite</span></td><td>La oficina responsable está evaluando tu solicitud dentro del plazo del TUPA.</td></tr>
                            <tr><td><span class="badge text-bg-warning">Observado</span></td><td>Falta un requisito o hay un error: debes subsanarlo en el plazo indicado.</td></tr>
                            <tr><td><span class="badge text-bg-success">Atendido</span></td><td>El trámite concluyó; puedes recoger el documento o la respuesta.</td></tr>
                            <tr><td><span class="badge text-bg-dark">Archivado</span></td><td>El expediente concluido se guarda en el archivo de la universidad.</td></tr>
                            </tbody>
                        </table>
                    </div>
                    <p class="small text-secondary mt-2 mb-0">Los movimientos que ves en «Seguimiento» los registra el personal de la UTD. El asistente no procesa pagos ni asigna números de expediente.</p>
                </div>
            </div>
        </div>

        <div class="col-lg-5">
            <div class="card tarjeta mb-4" id="derivar">
                <div class="card-body">
                    <h2 class="h5 titulo-seccion"><i class="bi bi-compass"></i> ¿A qué oficina debo ir?</h2>
                    <p class="small text-secondary">Describe tu consulta con tus palabras y te indicamos la dependencia competente.</p>
                    <form method="get" action="${ctx}/derivacion#derivar">
                        <textarea class="form-control mb-2" name="consulta" rows="3" maxlength="300" required
                                  placeholder="Ej.: quiero saber mis notas del semestre pasado"><c:out value="${consulta}"/></textarea>
                        <button class="btn btn-primary w-100"><i class="bi bi-search"></i> Buscar dependencia</button>
                    </form>
                    <c:if test="${not empty consulta}">
                        <c:choose>
                            <c:when test="${empty resultados}">
                                <div class="alert alert-info small mt-3 mb-0">No encontramos una dependencia para esa consulta. Prueba con otras palabras,
                                    usa la <a href="${ctx}/orientacion">orientación guiada</a> o acércate a la UTD (mesa de partes), que te orientará.</div>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="r" items="${resultados}" varStatus="st">
                                    <div class="border rounded p-3 mt-3 ${st.first ? 'border-primary' : ''}">
                                        <c:if test="${st.first}"><span class="badge text-bg-primary mb-1">Dependencia sugerida</span></c:if>
                                        <c:if test="${r.dependencia().utd}"><span class="badge text-bg-success mb-1">Corresponde a la UTD</span></c:if>
                                        <h3 class="h6 mb-1"><c:out value="${r.dependencia().nombre}"/></h3>
                                        <p class="small mb-1"><c:out value="${r.regla().indicacion}"/></p>
                                        <p class="small text-secondary mb-2">Tema: <c:out value="${r.regla().tema}"/></p>
                                        <c:forEach var="p" items="${r.dependencia().puntos}">
                                            <p class="small mb-1"><i class="bi bi-geo-alt"></i> <strong><c:out value="${p.nombre}"/></strong>
                                                <c:if test="${not empty p.referencia}">, <c:out value="${p.referencia}"/></c:if><br>
                                                <c:out value="${p.sede}"/> &middot; <c:out value="${p.horario}"/></p>
                                        </c:forEach>
                                        <c:forEach var="ca" items="${r.dependencia().canales}">
                                            <p class="small mb-1 canal-item"><i class="bi ${ca.icono}"></i>
                                                <c:choose>
                                                    <c:when test="${ca.enlace}"><a href="<c:out value='${ca.valor}'/>" target="_blank" rel="noopener"><c:out value="${ca.nombre}"/></a></c:when>
                                                    <c:otherwise><c:out value="${ca.nombre}"/>: <c:out value="${ca.valor}"/></c:otherwise>
                                                </c:choose></p>
                                        </c:forEach>
                                        <a class="btn btn-sm btn-outline-primary mt-1" href="${ctx}/ubicacion?dependencia=${r.dependencia().id}#dep${r.dependencia().id}"><i class="bi bi-map"></i> Ver en el mapa</a>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </c:if>
                </div>
            </div>

            <div class="card tarjeta" id="retroalimentacion">
                <div class="card-body">
                    <h2 class="h5 titulo-seccion"><i class="bi bi-megaphone"></i> ¿Encontraste información inexacta?</h2>
                    <%@ include file="fragmentos/retroalimentacion.jspf" %>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="fragmentos/pie.jspf" %>
