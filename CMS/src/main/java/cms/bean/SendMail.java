package cms.bean;

import java.sql.Timestamp;

import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pdap_apply_log")
public class SendMail {

	@Column(name = "SN")
	@Id
	private int sn;
	@Column(name = "APPLICATION_TYPE")
	private String application_type;
	@Column(name = "OPERATOR")
	private String operator;
	@Column(name = "OPERATORID")
	private String operatorId;
	@Column(name = "CONTACT")
	private String contact;
	@Column(name = "TEL")
	private String tel;
	@Column(name = "EMAIL")
	private String email;
	@Column(name = "REGID")
	private String regId;
	@Column(name = "ZONE1")
	private String zoned1;
	@Column(name = "PARKNAME")
	private String parkName;
	@Column(name = "IP")
	private String ip;
	@Column(name = "PARKID")
	private String parkId;
	@Column(name = "CREATED_TIME")
	private Timestamp create_time;
	@Column(name = "DEPT_ID")
	private String dept_id;
	@Column(name = "STATUS")
	private Integer status;
	@Column(name = "IS_ACTIVE")
	private String is_active;
	@Column(name = "EMAIL_SENT")
	private String email_sent;

	public int getSn() {
		return sn;
	}

	public void setSn(int sn) {
		this.sn = sn;
	}

	public String getApplication_type() {
		return application_type;
	}

	public void setApplication_type(String application_type) {
		this.application_type = application_type;
	}

	public String getOperator() {
		return operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public String getOperatorId() {
		return operatorId;
	}

	public void setOperatorId(String operatorId) {
		this.operatorId = operatorId;
	}

	public String getContact() {
		return contact;
	}

	public void setContact(String contact) {
		this.contact = contact;
	}

	public String getTel() {
		return tel;
	}

	public void setTel(String tel) {
		this.tel = tel;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRegId() {
		return regId;
	}

	public void setRegId(String regId) {
		this.regId = regId;
	}

	public String getZoned1() {
		return zoned1;
	}

	public void setZoned1(String zoned1) {
		this.zoned1 = zoned1;
	}

	public String getParkName() {
		return parkName;
	}

	public void setParkName(String parkName) {
		this.parkName = parkName;
	}

	public String getIp() {
		return ip;
	}

	public void setIp(String ip) {
		this.ip = ip;
	}

	public String getParkId() {
		return parkId;
	}

	public void setParkId(String parkId) {
		this.parkId = parkId;
	}

	public Timestamp getCreate_time() {
		return create_time;
	}

	public void setCreate_time(Timestamp create_time) {
		this.create_time = create_time;
	}

	public String getDept_id() {
		return dept_id;
	}

	public void setDept_id(String dept_id) {
		this.dept_id = dept_id;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getIs_active() {
		return is_active;
	}

	public void setIs_active(String is_active) {
		this.is_active = is_active;
	}

	public String getEmail_sent() {
		return email_sent;
	}

	public void setEmail_sent(String email_sent) {
		this.email_sent = email_sent;
	}

}