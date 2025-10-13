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
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;

import javax.jcr.*;
import javax.servlet.Servlet;
import javax.servlet.ServletException;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.osgi.framework.Constants;


@Component(
        service = Servlet.class, immediate = true,
        property = {
                Constants.SERVICE_DESCRIPTION + "=Collaudo Basic Auth Custom Servlet",
                "sling.servlet.methods=" + HttpConstants.METHOD_POST,
                "sling.servlet.paths=" + "/bin/sendmailformvideo"
        }
)
public class FormVideoServlet extends SlingAllMethodsServlet {
    private GoogleApiKeys googleApiKeys;


    @Reference(policy = ReferencePolicy.DYNAMIC, cardinality = ReferenceCardinality.OPTIONAL)
    protected volatile MailService mailService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws ServletException, IOException {

        String tokenCaptcha = request.getParameter("g-recaptcha-response");
        ResourceResolver resourceResolver = request.getResourceResolver();
        Session session = resourceResolver.adaptTo(Session.class);

        try {

            googleApiKeys = new GoogleApiKeys("enel-mx");
            ReCaptchaResponseModel validCaptcha = EnelUtils.verifyCaptcha(googleApiKeys.getGooggleCaptchaSecretKey(), tokenCaptcha, StringUtils.EMPTY);

            if (validCaptcha.getSuccess() &&
                    getValidField(request, "Nombre y apellido", EnelConstants.REGEX_NAME) &&
                    getValidField(request, "Empresa", EnelConstants.REGEX_COMPANY) &&
                    getValidField(request, "Teléfono", EnelConstants.REGEX_PHONE) &&
                    getValidField(request, "Correo electrónico", EnelConstants.REGEX_EMAIL) &&
                    request.getParameter("Correo electrónico") != null) {


                HtmlEmail mail = new HtmlEmail();
                mail.setCharset("UTF-8");
                Node nodo = session.getNode(request.getParameter("formstart"));
                if (nodo.hasProperty("mailto")) {
                    if (nodo.getProperty("mailto").isMultiple()) {
                        Value[] valueMails = nodo.getProperty("mailto").getValues();
                        String[] addressMails = new String[valueMails.length];

                        for (int i = 0; i < valueMails.length; i++) {
                            addressMails[i] = valueMails[i].getString();
                        }
                        mail.addTo(addressMails);
                    } else {
                        Value valueMail = nodo.getProperty("mailto").getValue();
                        String addressMail = valueMail.getString();
                        mail.addTo(addressMail);
                    }
                }

                mail.setFrom(nodo.hasProperty("from") ? nodo.getProperty("from").getValue().getString() : "robot.reemxwebs001@enel.com");
                mail.setMsg(createEmailTextForEvents(request, validCaptcha.getScore()));
                mail.setSubject(nodo.hasProperty("mailto") ? nodo.getProperty("subject").getValue().getString() : "Enel MX");

                mailService.send(mail);
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("redirectUrl", request.getParameter(":redirect"));
                responseData.put("success", true);
                responseData.put("message", "Operation completed successfully");

                String jsonResponse = new Gson().toJson(responseData);

                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(jsonResponse);


            } else {
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("redirectUrl", request.getParameter(":redirecterror"));
                responseData.put("success", false);
                responseData.put("message", "Validation failed");

                String jsonResponse = new Gson().toJson(responseData);

                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write(jsonResponse);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String createEmailTextForEvents(SlingHttpServletRequest request, Double score) {
        return "Acaba de recibir una nueva solicitud de suscripción al Portal MX conoce MEM por parte del siguiente interesado: " +
                "<br>" +
                "Los detalles de la solicitud son:" +
                "<ul><li>Nombre y apellido: " + StringEscapeUtils.escapeHtml4(request.getParameter("Nombre y apellido")) + "</li>" +
                "<li>Empresa : " + StringEscapeUtils.escapeHtml4(request.getParameter("Empresa")) + "</li>" +
                "<li>Teléfono: " + StringEscapeUtils.escapeHtml4(request.getParameter("Teléfono")) + "</li>" +
                "<li>Correo electrónico: " + StringEscapeUtils.escapeHtml4(request.getParameter("Correo electrónico")) + "</li>" +
                "<li>input-term: " + (request.getParameter("input-term")) + "</li>" +
                "<li>Score: " + score.toString() + "</li></ul>";

    }


    private Boolean getValidField(SlingHttpServletRequest request, String fieldName, String regex) {
        String fieldValue = request.getParameter(fieldName);

        Pattern pattern = Pattern.compile(regex);

        return !(fieldValue == null || fieldValue.trim().isEmpty() || !pattern.matcher(fieldValue).matches());
    }
}
