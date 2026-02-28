package com.honeyTokens.honeyTokens_server.core;

import java.io.IOException;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;

import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;

import lombok.extern.slf4j.Slf4j;

import com.honeyTokens.honeyTokens_server.features.alerts.model.Alert;
import com.honeyTokens.honeyTokens_server.features.tokens.model.Token;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;

// servicio para mandar el mail cuando se detecta un token, usa SENDGRID
@Service
@Slf4j
public class EmailService {

  private final String apiKey;
  private final String fromEmail;

  public EmailService(
      @Value("${SENDGRID_KEY:}") String apiKey,
      @Value("${honeytokens.mail.from:${HONEYTOKENS_MAIL_FROM:}") String fromEmail) {
    this.apiKey = apiKey;
    this.fromEmail = fromEmail;
  }

  @Async
  public void sendAlertMail(Token token, Alert alert) {
    try {
      // Plantilla HTML con los datos del token y el acceso.
      String htmlContent = """
          <html>
            <body style="font-family: Arial, sans-serif; color: #333;">
              <h2 style="color: #d9534f;">🚨 Alerta de HoneyToken Detectada</h2>
              <p><strong>Mensaje del usuario:</strong> %s</p>
              <hr>
              <h3>📋 Información del Token</h3>
              <ul>
                <li><strong>ID del Token:</strong> %s</li>
                <li><strong>URL Asociada:</strong> %s</li>
                <li><strong>Veces activado:</strong> %d</li>
              </ul>
              <h3>🌐 Detalles del Acceso</h3>
              <ul>
                <li><strong>ID de Alerta:</strong> %s</li>
                <li><strong>IP del cliente:</strong> %s</li>
                <li><strong>User-Agent:</strong> %s</li>
                <li><strong>Referer:</strong> %s</li>
                <li><strong>URL accedida:</strong> %s</li>
                <li><strong>Fecha y hora:</strong> %s</li>
              </ul>
              <hr>
              <p style="font-size: 12px; color: #777;">
                Este mensaje fue generado automáticamente por el sistema HoneyTokens Server🐝.
              </p>
            </body>
          </html>
          """.formatted(
          token.getMessage(),
          token.getTokenId(),
          token.getUrl(),
          token.getTimesActivated(),
          alert.getAlertId(),
          alert.getIpClient(),
          alert.getUserAgent(),
          Optional.ofNullable(alert.getReferer()).orElse("No disponible"),
          alert.getUrl(),
          alert.getTimeStamp());

      sendMail(
          token.getUser().getMail(),
          "Alerta de HoneyToken",
          htmlContent);

    } catch (IOException e) {
      log.error("No se pudo generar el correo de alerta.", e);
    }
  }

  @Async
  private void sendMail(String to, String subject, String body) throws IOException {
    // Si no hay API key configurada, no intentamos enviar.
    if (apiKey == null || apiKey.isBlank()) {
      log.warn("SENDGRID_KEY no configurada. Omitiendo envio de correo.");
      return;
    }

    Email from = new Email(fromEmail);
    Email toEmail = new Email(to);
    Content content = new Content("text/html", body);
    Mail mail = new Mail(from, subject, toEmail, content);

    // Envío vía SendGrid.
    SendGrid sg = new SendGrid(apiKey);
    Request request = new Request();

    try {
      request.setMethod(Method.POST);
      request.setEndpoint("mail/send");
      request.setBody(mail.build());
      Response response = sg.api(request);

      log.info("SendGrid status: {}", response.getStatusCode());
      log.debug("SendGrid body: {}", response.getBody());
      log.debug("SendGrid headers: {}", response.getHeaders());

    } catch (IOException e) {
      log.error("Error enviando correo con SendGrid.", e);
    }

  }

}
