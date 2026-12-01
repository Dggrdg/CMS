package cms.service;

import java.io.File;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ResponseBody;

import cms.bean.SendMail;
import cms.repository.SendMailRepository;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

@ResponseBody
@Service
public class SendMailService {

	SendMailRepository sendMaillRepository;

	public SendMailService(SendMailRepository sendMaillRepository) {
		this.sendMaillRepository = sendMaillRepository;
	}

	public ResponseEntity<String> sendMail() {
		File file = new File("/Users/humingxuan/Desktop/CmsFilePath/CMS.xlsx");

		if (!file.isFile()) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("找不到 CMS.xlsx，請確認檔案路徑");
		}

		Set<String> excelIps = new LinkedHashSet<>();
		DataFormatter formatter = new DataFormatter();

		try (Workbook workbook = WorkbookFactory.create(file)) {
			Sheet sheet = workbook.getSheetAt(0);

			for (Row row : sheet) {
				if (row.getRowNum() == 0) {
					continue;
				}

				String ip = formatter.formatCellValue(row.getCell(0)).trim();
				if (!ip.isEmpty()) {
					excelIps.add(ip);
				}
			}
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("讀取 CMS.xlsx 失敗");
		}

		if (excelIps.isEmpty()) {
			return ResponseEntity.badRequest().body("Excel 中沒有可處理的 IP");
		}

		// 用申請單號 SN 去重，同一張申請單在這次執行只通知一次。
		Map<Integer, SendMail> matchedBySn = new LinkedHashMap<>();

		for (String ip : excelIps) {
			for (SendMail record : sendMaillRepository.findByIp(ip)) {
				matchedBySn.put(record.getSn(), record);
			}
		}

		// 即使沒有單一 IP 完全符合，也要獨立檢查多 IP 的申請。
		for (SendMail record : sendMaillRepository.findMultiIp()) {
			for (String part : record.getIp().split("/")) {
				if (excelIps.contains(part.trim())) {
					matchedBySn.put(record.getSn(), record);
					break;
				}
			}
		}

		if (matchedBySn.isEmpty()) {
			return ResponseEntity.ok("沒有找到符合的申請資料，未寄送通知信");
		}

		List<SendMail> records = List.copyOf(matchedBySn.values());

		for (SendMail record : records) {
			sendMaillRepository.changeActiveStatus(record.getSn());
		}

		try {
			sendOutlook(records);
		} catch (MessagingException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("開通狀態已更新，但通知信未全部寄送成功");
		}

		return ResponseEntity.ok("已寄送 " + records.size() + " 封通知信");
	}

	public void sendOutlook(List<SendMail> sendMailList) throws MessagingException {
		// Outlook信箱
		String outLookMail = "PMAService@iisigroup.com";
		// Outlook密碼
		String outLookPassword = "Jv4xDY;T,r-@B@84r$YT";

		for (SendMail sendMail : sendMailList) {
			String application = "1".equals(sendMail.getApplication_type()) ? "(充電樁格位動態)" : "(一般格位動態)";

			Properties props = new Properties();
			props.put("mail.smtp.auth", "true");
			props.put("mail.smtp.starttls.enable", "true");
			props.put("mail.smtp.host", "smtp-mail.outlook.com");
			props.put("mail.smtp.port", "587");

			Session session = Session.getInstance(props, new Authenticator() {
				@Override
				protected PasswordAuthentication getPasswordAuthentication() {
					return new PasswordAuthentication(outLookMail, outLookPassword);
				}
			});

			try {

				Message message = new MimeMessage(session);
				message.setFrom(new InternetAddress(outLookMail));
				message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(sendMail.getEmail()));

				String body = """
						您好，

						您所申請的%s防火牆規則已開通完成，資訊如下：
						申請公司：%s
						開通 IP：%s
						開通狀態：已開通

						請儘速進行資料上傳測試。如有介接問題，請洽臺北市停車管理工程處 胡先生

						※ 本信件由系統自動發送，請勿直接回覆。

						臺北市停車管理工程處
						駐點工程師 胡銘軒
						電話 27590666#6537
						信箱 PMAService@iisigroup.com
						""".formatted(application, sendMail.getOperator(), sendMail.getIp());

				message.setSubject("開通防火牆通知");
				message.setText(body);
				Transport.send(message);

				sendMaillRepository.changeEmilSent(sendMail.getSn());
				System.out.println("信件已寄送給" + sendMail.getEmail());

			} catch (MessagingException e) {
				throw new RuntimeException(e);
			}
		}
	}
}
