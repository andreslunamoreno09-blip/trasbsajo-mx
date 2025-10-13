package com.enel.mx.core.beans;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang.builder.EqualsBuilder;

public class JobOfferBean implements Comparable<JobOfferBean> {

	private String contestNumber;
	private long datetime = 0L;
	private String dateFormatted;
	private String deparmentName;
	private String departmentDescription;
	private String country;
	private String region;
	private String city;
	private String jobDescription;
	private String jobTitle;
	private String jobTitleLocale;
	private String color;
	private String ENEL_5fDEP_5fOTH_5fACT_5f1;
	private String ENEL_5fDEP_5fOTH_5fACT_5f2;
	private String ENEL_5fDEP_5fOTH_5fACT_5f3;
	private String ENEL_5fDEP_5fOTH_5fACT_5f4;
	private String ENEL_5fDEP_5fOTH_5fACT_5f5;
	private String ENEL_5fDEP_5fPREV_5fACT;
	private String field;
	private String openDate;
	private String pagePath;

	@Override
	public int compareTo(JobOfferBean jobOffer) { // Order from most recent comparing the date in milliseconds
		int result = 0;
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX");
		Date thisOpenDate = null;
		Date jobOfferOpenDate = null;
		try {
			thisOpenDate = dateFormat.parse(this.openDate);
			jobOfferOpenDate = dateFormat.parse(jobOffer.getOpenDate());
		} catch (ParseException e) {
			e.printStackTrace();
		}

		long comparedDate = thisOpenDate.getTime() - jobOfferOpenDate.getTime();

		if (comparedDate > 0L) {
			result = -1;
		}

		if (comparedDate < 0L) {
			result = 1;
		}

		return result;
	}

	@Override
	public boolean equals(Object obj) {
		return EqualsBuilder.reflectionEquals(this, obj);
	}

	public String getContestNumber() {
		return contestNumber;
	}

	public void setContestNumber(String contestNumber) {
		this.contestNumber = contestNumber;
	}

	public long getDatetime() {
		return datetime;
	}

	public void setDatetime(long datetime) {
		this.datetime = datetime;
	}

	public String getDateFormatted() {
		return dateFormatted;
	}

	public void setDateFormatted(String dateFormatted) {
		this.dateFormatted = dateFormatted;
	}

	public String getDeparmentName() {
		return deparmentName;
	}

	public void setDeparmentName(String deparmentName) {
		this.deparmentName = deparmentName;
	}

	public String getDepartmentDescription() {
		return departmentDescription;
	}

	public void setDepartmentDescription(String departmentDescription) {
		this.departmentDescription = departmentDescription;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getJobDescription() {
		return jobDescription;
	}

	public void setJobDescription(String jobDescription) {
		this.jobDescription = jobDescription;
	}

	public String getJobTitle() {
		return jobTitle;
	}

	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}

	public String getJobTitleLocale() {
		return jobTitleLocale;
	}

	public void setJobTitleLocale(String jobTitleLocale) {
		this.jobTitleLocale = jobTitleLocale;
	}

	public String getColor() {
		return color;
	}

	public void setColor(String color) {
		this.color = color;
	}

	public String getENEL_5fDEP_5fOTH_5fACT_5f1() {
		return ENEL_5fDEP_5fOTH_5fACT_5f1;
	}

	public void setENEL_5fDEP_5fOTH_5fACT_5f1(String eNEL_5fDEP_5fOTH_5fACT_5f1) {
		ENEL_5fDEP_5fOTH_5fACT_5f1 = eNEL_5fDEP_5fOTH_5fACT_5f1;
	}

	public String getENEL_5fDEP_5fOTH_5fACT_5f2() {
		return ENEL_5fDEP_5fOTH_5fACT_5f2;
	}

	public void setENEL_5fDEP_5fOTH_5fACT_5f2(String eNEL_5fDEP_5fOTH_5fACT_5f2) {
		ENEL_5fDEP_5fOTH_5fACT_5f2 = eNEL_5fDEP_5fOTH_5fACT_5f2;
	}

	public String getENEL_5fDEP_5fOTH_5fACT_5f3() {
		return ENEL_5fDEP_5fOTH_5fACT_5f3;
	}

	public void setENEL_5fDEP_5fOTH_5fACT_5f3(String eNEL_5fDEP_5fOTH_5fACT_5f3) {
		ENEL_5fDEP_5fOTH_5fACT_5f3 = eNEL_5fDEP_5fOTH_5fACT_5f3;
	}

	public String getENEL_5fDEP_5fOTH_5fACT_5f4() {
		return ENEL_5fDEP_5fOTH_5fACT_5f4;
	}

	public void setENEL_5fDEP_5fOTH_5fACT_5f4(String eNEL_5fDEP_5fOTH_5fACT_5f4) {
		ENEL_5fDEP_5fOTH_5fACT_5f4 = eNEL_5fDEP_5fOTH_5fACT_5f4;
	}

	public String getENEL_5fDEP_5fOTH_5fACT_5f5() {
		return ENEL_5fDEP_5fOTH_5fACT_5f5;
	}

	public void setENEL_5fDEP_5fOTH_5fACT_5f5(String eNEL_5fDEP_5fOTH_5fACT_5f5) {
		ENEL_5fDEP_5fOTH_5fACT_5f5 = eNEL_5fDEP_5fOTH_5fACT_5f5;
	}

	public String getENEL_5fDEP_5fPREV_5fACT() {
		return ENEL_5fDEP_5fPREV_5fACT;
	}

	public void setENEL_5fDEP_5fPREV_5fACT(String eNEL_5fDEP_5fPREV_5fACT) {
		ENEL_5fDEP_5fPREV_5fACT = eNEL_5fDEP_5fPREV_5fACT;
	}

	public String getField() {
		return field;
	}

	public void setField(String field) {
		this.field = field;
	}

	public String getOpenDate() {
		return openDate;
	}

	public void setOpenDate(String openDate) {
		this.openDate = openDate;
	}

	public String getPagePath() {
		return pagePath;
	}

	public void setPagePath(String pagePath) {
		this.pagePath = pagePath;
	}
}