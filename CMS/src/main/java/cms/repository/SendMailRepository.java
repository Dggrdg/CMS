package cms.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import cms.bean.SendMail;

public interface SendMailRepository extends JpaRepository<SendMail, Integer> {

	@Transactional
	@Modifying
	@Query(value = "UPDATE pdap_apply_log SET IS_ACTIVE = '1' WHERE SN = :SN", nativeQuery = true)
	void changeActiveStatus(@Param("SN") int sn);
	
	@Transactional
	@Modifying
	@Query(value = "UPDATE pdap_apply_log SET EMAIL_SENT = '1' WHERE SN = :SN", nativeQuery = true)
	void changeEmilSent(@Param("SN") int sn);

	List<SendMail> findByIp(String ip);

	@Query(value = "SELECT * FROM pdap_apply_log WHERE IP LIKE '%/%'", nativeQuery = true)
	List<SendMail> findMultiIp();
}
