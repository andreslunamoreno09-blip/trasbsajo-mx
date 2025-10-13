package com.enel.mx.core.servlets;

import com.day.cq.mailer.MailService;
import com.enel.mx.core.constants.EnelConstants;
import com.enel.mx.core.models.ReCaptchaResponseModel;
import com.enel.mx.core.utils.EnelUtils;
import com.enel.mx.core.wcm.GoogleApiKeys;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.mail.HtmlEmail;
import org.apache.commons.text.StringEscapeUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.request.RequestParameter;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.osgi.framework.Constants;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import javax.activation.DataSource;
import javax.mail.util.ByteArrayDataSource;
import javax.jcr.Node;
import javax.jcr.Session;
import javax.jcr.Value;
import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;


@Component(
        service = Servlet.class, immediate = true,
        property = {
                Constants.SERVICE_DESCRIPTION + "=Form provider download documents",
                "sling.servlet.methods=" + HttpConstants.METHOD_POST,
                "sling.servlet.paths=" + "/bin/sendmailformproveedores"
        }
)
public class FormProviderServlet extends SlingAllMethodsServlet {
    private GoogleApiKeys googleApiKeys;
    private final String FORM_DOWLOAD_DOCUMENTS_ID = "download-documents";
    private final String FORM_BECOME_PROVIDER_ID = "become-provider";
    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB
    private Map<String, Object> jsonResponse = new HashMap<>();


    @Reference(policy = ReferencePolicy.DYNAMIC, cardinality = ReferenceCardinality.OPTIONAL)
    protected volatile MailService mailService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");

        try {
            String tokenCaptcha = request.getParameter("g-recaptcha-response");
            if (isValidRequest(request, tokenCaptcha)) {
                processRequest(request, jsonResponse);
            } else {
                jsonResponse.put("success", false);
            }
        } catch (Exception e) {
            jsonResponse.put("success", false);
            e.printStackTrace();
        }

        String jsonString = new Gson().toJson(jsonResponse);
        response.getWriter().write(jsonString);
    }

    private boolean isValidRequest(SlingHttpServletRequest request, String tokenCaptcha) {
        return tokenCaptcha != null && !tokenCaptcha.trim().isEmpty()
                && (FORM_DOWLOAD_DOCUMENTS_ID.equals(request.getParameter("idform")) ||
                FORM_BECOME_PROVIDER_ID.equals(request.getParameter("idform")));
    }

    private void processRequest(SlingHttpServletRequest request, Map<String, Object> jsonResponse) throws Exception {
        String tokenCaptcha = request.getParameter("g-recaptcha-response");
        googleApiKeys = new GoogleApiKeys("enel-mx");
        ReCaptchaResponseModel validCaptcha = EnelUtils.verifyCaptcha(googleApiKeys.getGooggleCaptchaSecretKey(), tokenCaptcha, StringUtils.EMPTY);

        if (validCaptcha.getSuccess()) {
            HtmlEmail mail = new HtmlEmail();
            mail.setCharset("UTF-8");
            ResourceResolver resourceResolver = request.getResourceResolver();
            String idform = request.getParameter("idform");
            String formStart = request.getParameter("formstart");
            Node nodeFormCrx = resourceResolver.adaptTo(Session.class).getNode(formStart);

            if (FORM_DOWLOAD_DOCUMENTS_ID.equals(idform) && validateFieldsDownload(request)) {
                sendDownloadDocumentsMail(request, mail, nodeFormCrx, validCaptcha.getScore());
                jsonResponse.put("success", true);
            } else if (FORM_BECOME_PROVIDER_ID.equals(idform) && validateFieldsProvider(request)) {
                sendBecomeProviderMail(request, mail, nodeFormCrx, validCaptcha.getScore());
            }else{
                jsonResponse.put("success", false);
            }
        } else {
            jsonResponse.put("success", false);
        }
    }

    private void sendDownloadDocumentsMail(SlingHttpServletRequest request, HtmlEmail mail, Node nodo, Double score) throws Exception {
        mail.addTo(getMailToAddresses(nodo));
        mail.setFrom(getPropertyValue(nodo, "from", "robot.reemxwebs001@enel.com"));
        mail.setSubject(getPropertyValue(nodo, "subject", "Enel"));
        mail.setMsg(createDownloadDocumentsEmailText(request, score));
        mailService.send(mail);
    }

    private void sendBecomeProviderMail(SlingHttpServletRequest request, HtmlEmail mail, Node nodo, Double score) throws Exception {
        mail.addTo(getMailToAddresses(nodo));
        mail.setFrom(getPropertyValue(nodo, "from", "robot.reemxwebs001@enel.com"));
        mail.setSubject(getPropertyValue(nodo, "subject", "Enel"));
        mail.setMsg(createBecomeProviderEmailText(request, score));

        RequestParameter fileParam = request.getRequestParameter("attached_file");
        if (fileParam != null) {
            InputStream inputStream = fileParam.getInputStream();
            long fileSize = fileParam.getSize();

            if (fileSize <= MAX_FILE_SIZE_BYTES) {
                String fileName = fileParam.getFileName();
                String mimeType = getMimeType(fileName);
                DataSource dataSource = new ByteArrayDataSource(inputStream, mimeType);
                mail.attach(dataSource, fileName, fileName);
                jsonResponse.put("success", true);
            } else {
                jsonResponse.put("error", "El archivo adjunto excede el límite de tamaño permitido (5MB).");
                return;
            }
        }

        mailService.send(mail);
    }

    private String[] getMailToAddresses(Node nodo) throws Exception {
        if (nodo.hasProperty("mailto")) {
            if (nodo.getProperty("mailto").isMultiple()) {
                Value[] valueMails = nodo.getProperty("mailto").getValues();
                String[] addressMails = new String[valueMails.length];
                for (int i = 0; i < valueMails.length; i++) {
                    addressMails[i] = valueMails[i].getString();
                }
                return addressMails;
            } else {
                String addressMail = nodo.getProperty("mailto").getValue().getString();
                return new String[]{addressMail};
            }
        }
        return new String[]{};
    }

    private String getPropertyValue(Node node, String propertyName, String defaultValue) throws Exception {
        if (node.hasProperty(propertyName)) {
            return node.getProperty(propertyName).getValue().getString();
        }
        return defaultValue;
    }

    private String createDownloadDocumentsEmailText(SlingHttpServletRequest request, Double score) {
        return "Acaba de recibir una nueva solicitud de acceso a las politicas  por parte del siguiente interesado: " +
                "<br>" +
                "Los detalles de la solicitud son:" +
                "<ul><li>Número de contrato: " + StringEscapeUtils.escapeHtml4(request.getParameter("contractNumber")) + "</li>" +
                "<li>Correo electrónico: " + StringEscapeUtils.escapeHtml4(request.getParameter("Correo electrónico")) + "</li>" +
                "<li>input-term: " + (request.getParameter("input-term")) + "</li>" +
                "<li>Score validacion Captcha: " + score.toString() + "</li></ul>";
    }

    private String createBecomeProviderEmailText(SlingHttpServletRequest request, Double score) {
        return "Acaba de recibir una nueva solicitud de convertirse en proveedor  por parte del siguiente interesado: " +
                "<br>" +
                "Los detalles de la solicitud son:" +
                "<ul><li>Nombre y apellido: " + StringEscapeUtils.escapeHtml4(request.getParameter("first_name")) + " " + StringEscapeUtils.escapeHtml4(request.getParameter("last_name")) + "</li>" +
                "<li>Empresa: " + StringEscapeUtils.escapeHtml4(request.getParameter("company")) + "</li>" +
                "<li>Teléfono: " + StringEscapeUtils.escapeHtml4(request.getParameter("mobile")) + "</li>" +
                "<li>Correo electrónico: " + StringEscapeUtils.escapeHtml4(request.getParameter("email")) + "</li>" +
                "<li>Descripçión: " + StringEscapeUtils.escapeHtml4(request.getParameter("description")) + "</li>" +
                "<li>input-term: " + (request.getParameter("input-term")) + "</li>" +
                "<li>input-term-marketing: " + (request.getParameter("input-term-marketing")) + "</li>" +
                "<li>Score validación Captcha: " + score.toString() + "</li></ul>";
    }

    private String getMimeType(String fileName) {
        if (fileName.endsWith(".pdf")) {
            return "application/pdf";
        } else if (fileName.endsWith(".doc")) {
            return "application/msword";
        } else if (fileName.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        } else if (fileName.endsWith(".pptx")) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        } else if (fileName.endsWith(".ppt")) {
            return "application/vnd.ms-powerpoint";
        } else {
            return "application/octet-stream";
        }
    }

    private Boolean validateFieldsDownload(SlingHttpServletRequest request) {
        return getValidField(request, "contractNumber", EnelConstants.REGEX_CONTRACT_NUMBER) &&
                getValidField(request, "Correo electrónico", EnelConstants.REGEX_EMAIL);
    }

    private Boolean validateFieldsProvider(SlingHttpServletRequest request) {
        return getValidField(request, "first_name", EnelConstants.REGEX_NAME) &&
                getValidField(request, "last_name", EnelConstants.REGEX_NAME) &&
                getValidField(request, "company", EnelConstants.REGEX_COMPANY) &&
                getValidField(request, "mobile", EnelConstants.REGEX_PHONE) &&
                getValidField(request, "email", EnelConstants.REGEX_EMAIL) &&
                !getValidField(request, "description", EnelConstants.REGEX_DETECT_URL);
    }

    private Boolean getValidField(SlingHttpServletRequest request, String fieldName, String regex) {
        String fieldValue = request.getParameter(fieldName);
        Pattern pattern = Pattern.compile(regex);
        return !(fieldValue == null || fieldValue.trim().isEmpty() || !pattern.matcher(fieldValue).matches());
    }
}