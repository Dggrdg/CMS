package cms.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import cms.service.SendMailService;

@Controller
@RequestMapping("/cms")
public class SendMailController {

	@Autowired
	SendMailService sendMailService;

	@PostMapping("/sendMail")
	public ResponseEntity<String> sendMail() throws IOException {
		try {
			return sendMailService.sendMail();
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
		}
	}

}
