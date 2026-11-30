package cms.service;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Properties;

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

	public ResponseEntity<String> sendMail() throws IOException {

		SendMail sendMail;

		File file = new File("/Users/humingxuan/Desktop/CmsFilePath/CMS.xlsx");

		if (file.exists()) {
			try {
				Workbook workbook = WorkbookFactory.create(file);
				Sheet sheet = workbook.getSheetAt(0);
				for (Row row : sheet) {
					// 不讀取標題欄位
					if (row.getRowNum() == 0) {
						continue;
					}

					String ip = row.getCell(0).getStringCellValue();

					List<SendMail> sendMailList1 = sendMaillRepository.findByIp(ip);

					for (SendMail s : sendMailList1) {

						List<SendMail> sendMailList;

						try {
							sendMaillRepository.changeActiveStatus(s.getSn());
							System.out.println("已變更" + s.getIp() + "開通狀態");
						} catch (Exception e) {
							return ResponseEntity.status(HttpStatus.BAD_REQUEST)
									.body("設定開通狀態發生錯誤，錯誤原因如下：" + e.getMessage());
						}

						try {
							sendMailList = sendMaillRepository.findMultiIp();
							for (SendMail sendMails : sendMailList) {
								String[] ipArray = sendMails.getIp().split("/");
								for (String ipString : ipArray) {
									if (ipString == ip) {
										try {
											sendMaillRepository.changeActiveStatus(sendMails.getSn());
										} catch (Exception e) {
											return ResponseEntity.status(HttpStatus.BAD_REQUEST)
													.body("設定開通狀態發生錯誤，錯誤原因如下：" + e.getMessage());
										}
									}
								}
							}
						} catch (Exception e) {
							return ResponseEntity.status(HttpStatus.BAD_REQUEST)
									.body("處理同時申請多筆發生錯誤，錯誤原因如下：" + e.getMessage());
						}

						try {
							sendOutlook(s.getIp(), s.getEmail(), s.getApplication_type(), s.getOperator());
							System.out.println("已寄出" + s.getOperator() + "所申請" + s.getIp() + "通知信");
						} catch (Exception e) {
							return ResponseEntity.status(HttpStatus.BAD_REQUEST)
									.body("發送通知信發生錯誤，錯誤原因如下：" + e.getMessage());
						}
					}
				}
			} catch (Exception e) {
				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
			}
			return ResponseEntity.status(HttpStatus.OK).body("檔案存在");
		} else {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("檔案不存在");
		}

	}

	public void sendOutlook(String IP, String mail, String applicationType, String operator) {
//		Outlook信箱
		String outLookMail = "PMAService@iisigroup.com";
//		Outlook密碼
		String outLookPassword = "Jv4xDY;T,r-@B@84r$YT";
//      剩餘格位類別
		String application;

		if (applicationType == "1") {
			application = "(充電樁格位動態)";
		} else {
			application = "(一般格位動態)";
		}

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
			message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(mail));

			String body = """
					您好，

					您所申請的%s防火牆規則已開通完成，資訊如下：
					申請公司：%s
					開通 IP：%s
					開通狀態：已開通

					請儘速進行資料上傳測試。如有介接問題，請洽臺北市停車管理工程處 胡先生，電話：(02) 2759-0666 分機 6537。

					※ 本信件由系統自動發送，請勿直接回覆。

					臺北市停車管理工程處
					""".formatted(application, operator, IP);

			message.setText(body);

			Transport.send(message);

			System.out.println("信件已寄送給" + mail);

		} catch (MessagingException e) {
			throw new RuntimeException(e);
		}
	}
}
