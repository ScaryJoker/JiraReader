package com.jirareader.logistiq;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

public class JiraReader {

	public static void main(String[] args) {

		JiraClass jiraClass = new JiraClass();

		String path = System.getProperty("user.dir") + "/src/test/resources/JiraDumpFile.txt";
		String csv = System.getProperty("user.dir") + "/src/test/resources/JiraStatus.csv";
		Set<String> jiraIds = new HashSet<String>();
		List<String> JiraList = new ArrayList<String>();
		Pattern pattern = Pattern.compile("(LG|HOMER)-\\d+");

		try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
			String line;

			while ((line = reader.readLine()) != null) {

				Matcher matcher = pattern.matcher(line);
				while (matcher.find()) {
					String match = matcher.group();
					jiraIds.add(match);
				}
			}
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}

		System.out.println(jiraIds);

		WebDriver driver = new ChromeDriver();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		driver.get("https://homerload.atlassian.net/login");

//		WebElement email = wait
//				.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@name='username'])[1]")));
		driver.findElement(By.xpath("(//input[@name='username'])[1]")).sendKeys("mohammed.asif@logistiq.io");

		driver.findElement(By.xpath("//span[contains(text(),'Continue')]")).click();
//		WebElement pass = wait
//				.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("(//input[@name='password'])[1]")));
		driver.findElement(By.xpath("(//input[@name='password'])[1]")).sendKeys("Apr@2026");
		driver.findElement(By.xpath("//span[contains(text(),'Log in')]")).click();
		try {
			Thread.sleep(10000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		String title = null, status = null, assignee = null, qaAssignee = null;
		for (String jira : jiraIds) {
			driver.navigate().to("https://homerload.atlassian.net/browse/" + jira);
			jiraClass.setId(jira);

			try {
				title = driver
						.findElement(By.xpath(
								"//h1[contains(@data-testid,'issue.views.issue-base.foundation.summary.heading')]"))
						.getText();

				jiraClass.setTitle(title);
			} catch (Exception e) {
				jiraClass.setTitle(" ");
			}
			try {
				status = driver.findElement(By.xpath("//button[@id='issue.fields.status-view.status-button']/span[1]"))
						.getText();
				jiraClass.setStatus(status);
			} catch (Exception e) {
				jiraClass.setStatus(" ");
			}
			try {
				assignee = driver.findElement(By.xpath(
						"//div[@data-testid='issue.views.field.user.assignee']/div/div/span/div/div/div/span/span"))
						.getText();
				jiraClass.setAssignee(assignee);
			} catch (Exception e) {
				jiraClass.setAssignee(" ");
			}
			try {
				qaAssignee = driver.findElement(By.xpath(
						"//button[contains(@aria-label,'QA Assignee')]/following-sibling::* /span/div/div/div/span/span"))
						.getText();
				jiraClass.setQaAssignee(qaAssignee);
			} catch (Exception e) {
				jiraClass.setQaAssignee(" " + e);
			}
			System.out.println(jira + "," + title + "," + status + "," + assignee + "," + qaAssignee);
			JiraList.add(jira + "," + title + "," + status + "," + assignee + "," + qaAssignee);
		}

		driver.quit();

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(csv))) {
			writer.write("JiraId,Title,Status,Assignee,QA_Assignee");
			writer.newLine();
			for (String line : JiraList) {
				writer.write(line);
				writer.newLine();
			}
			writer.flush();

		} catch (Exception e) {
			// TODO: handle exception
		}

	}

}
