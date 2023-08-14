package com.wanda.epc.utils;


import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

@Component
public class HTTPClient {

    public static String sendPost(String url, String formData, String cookie) throws IOException {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            URL urlObj = new URL(url);
            connection = (HttpURLConnection) urlObj.openConnection();
            if (StringUtils.isNotBlank(cookie)) {
                connection.setRequestProperty("Cookie", cookie);
            }
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            connection.setDoOutput(true);
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = formData.getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                return response.toString();
            } else {
                return null;
            }
        } finally {
            if (reader != null) {
                reader.close();
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

//    public static void main(String[] args) {
//        String url = "http://10.12.78.150:8000/action.ashx?action=GetEnergyAnalyseLineChart";
//        String jsonInput = "{ \"particle\":0, \"Unit\":\"0\", \"MinutesNum\":\"10\", \"StartTime\":\"2023-08-14\", \"EndTime\":\"2023-08-14\", \"ObjectId\":1, \"ObjectChildren\":[ 2 ], \"ObjType\":1, \"ItemCode\":\"01000\", \"QueryType\":1, \"IsDevice\":0, \"IsDetail\":0 }";
//        String cookie = "ASP.NET_SessionId=5qc5uyupxnqcgekucjwqje5k; XLWDM=4; islogin=1; userid=XLWDM; isMpop=True; usergroupid=4";
//
//        try {
//            // Encode the JSON data
//            String encodedData = URLEncoder.encode("inputs", "UTF-8") + "=" + URLEncoder.encode(jsonInput, "UTF-8");
//
//            String response = sendPost(url, encodedData, cookie);
//            JSONObject responseObject = new JSONObject(response);
//            JSONArray orderList = responseObject.getJSONArray("OrderLst");
//            System.err.println(orderList);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

//    public static void main(String[] args) throws Exception {
//        String url = "http://10.12.78.150:4567/?wsdl";
//        String jsonInput = "<SOAP-ENV:Envelope xmlns:SOAP-ENV=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"> <SOAP-ENV:Body><ns:ser-GetRealData xmlns:ns=\"urn:ser_login\"> <json>18,10,142156000;18,10,142158000;18,10,142160000;18,10,142162000;18,10,142164000;18,10,162198000;18,10,162200000;18,10,162202000;18,10,162204000;18,10,162206000;18,10,162196000</json></ns:ser-GetRealData> </SOAP-ENV:Body> </SOAP-ENV:Envelope>";
//
//        try {
//            String response = sendPost(url, jsonInput, null);
//            System.err.println(response);
//
//            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
//            DocumentBuilder builder = factory.newDocumentBuilder();
//            InputSource inputSource = new InputSource(new StringReader(response));
//            Document document = builder.parse(inputSource);
//
//            Node dataNode = document.getElementsByTagName("sReturn").item(0);
//            String dataValue = dataNode.getTextContent();
//            System.err.println(dataValue);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

}