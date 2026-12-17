package ru.edu.pr12;

import java.nio.file.*;
import java.util.*;

public class SelfCheck {
    private static int passed, failed;
    private static final ChannelFactory F = new ChannelFactory();
    private static final NotificationService S = new NotificationService(F);
    private static NotificationRequest req(ChannelType t, String to) {
        return new NotificationRequest(t, to, "hello");
    }
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if (ok) passed++; else failed++;
    }
    private static boolean rejects(Runnable action) {
        try { action.run(); return false; } catch (IllegalArgumentException ex) { return true; }
    }
    public static int addCascadeCount(NotificationResult r) {
        if (r == null) throw new IllegalArgumentException("result is null");
        String detail = r.details();
        if (detail == null || !detail.startsWith("switches=")) return 0;
        return Integer.parseInt(detail.substring(9, detail.indexOf(';')));
    }
    private static NotificationService fake(Set<ChannelType> ok, List<ChannelType> calls) {
        return new NotificationService(new ChannelFactory() {
            @Override public NotificationChannel get(ChannelType t) {
                return new NotificationChannel() {
                    public boolean supports(NotificationRequest r) { return true; }
                    public NotificationResult send(NotificationRequest r) {
                        calls.add(t);
                        return new NotificationResult(ok.contains(t), "fake " + t);
                    }
                };
            }
        });
    }
    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--interactive")) {
            try (Scanner sc = new Scanner(System.in)) {
                while(sc.hasNextLine()) {
                    String line = sc.nextLine();
                    if (line.isEmpty() || line.equalsIgnoreCase("exit")) break;
                    System.out.println(parse(line));
                }
            }
            return;
        }
        ChannelType email=ChannelType.EMAIL, sms=ChannelType.SMS, internal=ChannelType.INTERNAL;
        NotificationRequest r=req(email,"user@example.com");
        check("record",r.type()==email && r.recipient().equals("user@example.com") && r.message().equals("hello"));
        check("email valid",new EmailChannel().supports(r));
        check("email invalid",!new EmailChannel().supports(req(email,"user")));
        check("email send",new EmailChannel().send(r).success());
        check("sms valid",new SmsChannel().supports(req(sms,"+79990000000")));
        check("sms invalid",!new SmsChannel().supports(req(sms,"89990000000")));
        check("sms send",new SmsChannel().send(req(sms,"+79990000000")).success());
        check("internal valid",new InternalChannel().supports(req(internal,"u-100")));
        check("internal invalid",!new InternalChannel().supports(req(internal,"")));
        check("factory email",F.get(email).getClass()==EmailChannel.class);
        check("factory SMS",F.get(sms).getClass()==SmsChannel.class);
        check("factory internal",F.get(internal).getClass()==InternalChannel.class);
        check("service email",S.notify(r).success());
        check("service invalid SMS",!S.notify(req(sms,"bad")).success() && S.notify(req(sms,"bad")).details().equals("invalid recipient"));
        check("service blank internal",!S.notify(req(internal,"")).success());
        check("service null type",rejects(()->S.notify(req(null,"user"))));
        check("service empty message",!S.notify(new NotificationRequest(email,"user@example.com","")).success());
        List<ChannelType> calls = new ArrayList<>();
        check("DI fake",fake(Set.of(sms),calls).notify(req(sms,"custom")).success() && calls.equals(List.of(sms)));
        calls.clear();
        NotificationResult first=fake(Set.of(email),calls).notify(r);
        check("27A first succeeds",first.success() && calls.equals(List.of(email)));
        calls.clear();
        NotificationResult second=fake(Set.of(sms),calls).notify(r);
        check("27A second succeeds",second.success() && calls.equals(List.of(email,sms)));
        calls.clear();
        NotificationResult third=fake(Set.of(internal),calls).notify(r);
        check("27A third succeeds",third.success() && calls.equals(List.of(email,sms,internal)));
        calls.clear();
        NotificationResult all=fake(Set.of(),calls).notify(r);
        check("27A all fail",!all.success() && calls.equals(List.of(email,sms,internal)));
        check("27B zero",addCascadeCount(first)==0);
        check("27B one",addCascadeCount(second)==1);
        check("27B two",addCascadeCount(third)==2 && addCascadeCount(all)==2);
        check("27B ordinary",addCascadeCount(new NotificationResult(true,"SMS sent"))==0);
        System.out.println("Unit PASS: "+passed);
        int row=0;
        for(String line: Files.readAllLines(Path.of("data/sample.csv"))) {
            if(line.startsWith("#")||line.startsWith("type;")) continue;
            String[] a=line.split(";",-1);
            NotificationResult res=parse(String.join(";",Arrays.copyOf(a,Math.min(a.length,3))));
            check("data/"+(++row),a.length==4 && res.success()==a[3].equals("OK"));
        }
        System.out.printf("PASS=%d FAIL=%d%n",passed,failed);
        if(failed>0) System.exit(1);
    }
    private static NotificationResult parse(String line) {
        try {
            String[] a=line.split(";",-1);
            if(a.length!=3 || !a[0].equals(a[0].strip()) || !a[1].equals(a[1].strip()) || !a[2].equals(a[2].strip()))
                throw new IllegalArgumentException("format");
            return S.notify(new NotificationRequest(ChannelType.valueOf(a[0]),a[1],a[2]));
        } catch(IllegalArgumentException ex) { return new NotificationResult(false,ex.getMessage()); }
    }
}
