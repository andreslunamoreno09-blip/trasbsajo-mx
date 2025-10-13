package com.enel.mx.core.utils;

import com.enel.mx.core.models.ReCaptchaResponseModel;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public abstract class EnelUtils {
	private static Logger LOG = LoggerFactory.getLogger(EnelUtils.class);

	public static final String SLING_ALIAS = "sling:alias";

	public static boolean isExternalLink(String path) {
		return StringUtils.isNotBlank(path) && (path.startsWith("http://") || path.startsWith("https://"));
	}

	/**
	 * stripHTML
	 *
	 * @param value
	 * @return
	 */
	public static String stripHTML(String value) {
		String finalString = "";
		boolean inTag = false;
		for (int i = 0; i < value.length(); i++) {
			if (!inTag) {
				if (value.charAt(i) != '<' && value.charAt(i) != '>') {
					finalString += value.charAt(i);
				} else if (value.charAt(i) == '<') {
					inTag = true;
				}
			} else if (value.charAt(i) == '>') {
				inTag = false;
			}
		}

		return finalString;
	}

	public static ReCaptchaResponseModel verifyCaptcha(String key, String captchaResponse, String clientIp) throws Exception {

		try {
			String url = "https://www.google.com/recaptcha/api/siteverify";
			String params = "";
			Gson gson = new Gson();
			ReCaptchaResponseModel reCaptchaResponse = null;
			if (StringUtils.isNotBlank(clientIp)) {
				params = "secret=" + key + "&response=" + captchaResponse + "&remoteip=" + clientIp;
			} else {
				params = "secret=" + key + "&response=" + captchaResponse;
			}

			HttpURLConnection http = (HttpURLConnection) new URL(url).openConnection();
			http.setDoOutput(true);
			http.setRequestMethod("POST");
			http.setRequestProperty("Content-Type",
					"application/x-www-form-urlencoded; charset=UTF-8");
			OutputStream out = http.getOutputStream();
			out.write(params.getBytes("UTF-8"));
			out.flush();
			out.close();

			InputStream res = http.getInputStream();
			BufferedReader rd = new BufferedReader(new InputStreamReader(res, "UTF-8"));

			StringBuilder sb = new StringBuilder();
			int cp;
			while ((cp = rd.read()) != -1) {
				sb.append((char) cp);
			}
			JsonElement jsonElement = new JsonParser().parse(sb.toString());
			JsonObject json = new JsonObject();
			if(jsonElement != null){
				json = jsonElement.getAsJsonObject();
				reCaptchaResponse = gson.fromJson(jsonElement, ReCaptchaResponseModel.class);
			}

			res.close();
			LOG.debug("verifyCaptcha GOOGLE service response=  {}",json);

			return reCaptchaResponse;
		}catch (Exception e){
			LOG.error("verifyCaptcha GOOGLE EXCEPTION",e);
		}
		return null;
	}

	public static String getConfigValueBySitename(String[] array, String appName){
		if(array != null && array.length > 0 && org.apache.commons.lang3.StringUtils.isNotBlank(appName)){
			for(String s : array){
				if(s.startsWith(appName)){
					return s.substring(appName.length()+1);
				}
			}
		}
		return "";
	}


}
