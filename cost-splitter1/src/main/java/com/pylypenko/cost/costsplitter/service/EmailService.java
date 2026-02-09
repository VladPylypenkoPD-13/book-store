package com.pylypenko.cost.costsplitter.service;

import com.pylypenko.cost.costsplitter.contoller.model.Balance;
import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import jakarta.mail.*;
import jakarta.mail.internet.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import jakarta.mail.PasswordAuthentication;

@Service
public class EmailService {
    public static final String COST_SPLITTER_BALANCE = "Баланс у Cost Splitter";
    public static final String COST_SPLITTER_NEW_EXPENSE = "Нова витрата in Cost Splitter";
    public static final String CONTENT_TYPE = "text/html; charset=utf-8";
    public static final String MAIL_PASSWORD = "ibpr wzki ntat xywl";
    public static final String MAIL_USERNAME = "k95255435@gmail.com";
    private final GroupRepository repository;

    private final BalanceService balanceService;
    private final Properties prop;

    private final UserRepository userRepository;

    @Autowired
    public EmailService(GroupRepository repository, BalanceService balanceService, UserRepository userRepository) {
        this.repository = repository;
        this.balanceService = balanceService;
        this.userRepository = userRepository;
        prop = new Properties();

        prop.put("mail.smtp.auth", true);
        prop.put("mail.smtp.starttls.enable", "true");
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.ssl.trust", "smtp.gmail.com");

    }

    public void sendBalanceEmails(Integer groupId) throws MessagingException {
        Group group = repository.findById(groupId).get();
        String body = createBody(group);
        InternetAddress[] addressesTo = getAddressesTo(group);
        String subject = COST_SPLITTER_BALANCE;

        sendEmail(body, addressesTo, subject);
    }

    private void sendEmail(String body, InternetAddress[] addressesTo, String subject) throws MessagingException {
        Session session = Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(MAIL_USERNAME, MAIL_PASSWORD);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(MAIL_USERNAME));
        message.setRecipients(
                Message.RecipientType.TO, addressesTo);
        message.setSubject(subject);


        MimeBodyPart mimeBodyPart = new MimeBodyPart();
        mimeBodyPart.setContent(body, CONTENT_TYPE);

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(mimeBodyPart);

        message.setContent(multipart);

        Transport.send(message);
    }

    private InternetAddress[] getAddressesTo(Group group) throws AddressException {
        List<User> users = group.getUsers();

        String addresses = users.stream().map(User::getEmail).collect(Collectors.joining(","));

        return  InternetAddress.parse(addresses);
    }

    String createBody(Group group) {
        Balance balance = balanceService.calculateBalanceForGroup(group.getId());
        return "Баланс у групі " + group.getName() + ".<br/>" + toStringUkr(balance);
    }


    public String toStringUkr(Balance balance) {
        return "Загальна сума витрат: " + balance.getTotalAmount() +
                " " + balance.getCurrency() +
                ".<br/>Борги: <br/>" + printBalancesSheet(balance.getBalanceSheet());
    }

    String printBalancesSheet(Map<String, Map<String, BigDecimal>> balanceSheet) {
        boolean isEmpty = true;
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, Map<String, BigDecimal>> allBalances : balanceSheet.entrySet()) {
            for (Map.Entry<String, BigDecimal> userBalance : allBalances.getValue().entrySet()) {
                if (userBalance.getValue().compareTo(BigDecimal.ZERO) > 0) {
                    isEmpty = false;
                    printBalance(allBalances.getKey(), userBalance.getKey(), userBalance.getValue(), builder);
                }
            }
        }

        if (isEmpty) {
            System.out.println("No balances");
        }

        return builder.toString();
    }
    private void printBalance(String user1Name, String user2Name, BigDecimal amount, StringBuilder builder) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            builder.append(user1Name).append(" заборгував користувачу").append(user2Name).append(": ").append(amount.abs()).append("<br/>");
        } else if (amount.compareTo(BigDecimal.ZERO) > 0) {
            builder.append(user2Name).append(" заборгував користувачу ").append(user1Name).append(": ").append(amount.abs()).append("<br/>");
        }
    }

    public void sendExpenseEmails(Expense expense) throws MessagingException {
        User user = userRepository.findById(expense.getPayer().getId()).get();
        Group group = repository.findById(expense.getGroupId()).get();

        String body = "Користувач " + user.getUsername() + " створив нову витрату: " + expense.getNote() +
                " на суму " + expense.getAmount() + " " + group.getCurrency() +
                " у групі " + group.getName();

        List<User> users = group.getUsers();
        String addresses = users.stream()
                .filter(u -> !u.getId().equals(expense.getPayer().getId()))
                .map(User::getEmail).collect(Collectors.joining(","));
        InternetAddress[] addressesTo =  InternetAddress.parse(addresses);

        sendEmail(body, addressesTo, COST_SPLITTER_NEW_EXPENSE);
    }
}
