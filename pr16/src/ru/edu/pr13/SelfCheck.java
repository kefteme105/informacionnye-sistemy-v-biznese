package ru.edu.pr13;

import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class SelfCheck {
    private static int passed, failed;
    private static final DocumentProcessor P = new DocumentProcessor();
    private static final BatchProcessor B = new BatchProcessor(P);
    private static Document doc(String id,int size){return new Document(id,size,"PDF");}
    private static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS " : "FAIL ") + name);
        if(ok) passed++; else failed++;
    }
    private static boolean rejects(Runnable a) {
        try { a.run(); return false; } catch(IllegalArgumentException e){return true;}
    }
    public static int addLoggedErrorCount(BatchResult r) { return r.loggedErrorCount(); }
    private static List<Document> many(int n) {
        List<Document> a=new ArrayList<>();
        for(int i=0;i<n;i++) a.add(doc("D"+i,i));
        return a;
    }
    private static Document parse(String line) {
        String[] x=line.split(";",-1);
        if(x.length!=3) throw new IllegalArgumentException("format");
        return new Document(x[0],Integer.parseInt(x[1]),x[2]);
    }
    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("--interactive")){
            try(Scanner sc=new Scanner(System.in)) {
                List<Document> docs=new ArrayList<>();
                while(sc.hasNextLine()){
                    String line=sc.nextLine();
                    if(line.isEmpty()||line.equalsIgnoreCase("exit")) break;
                    try{docs.add(parse(line));}catch(IllegalArgumentException e){System.err.println("FAILED input: "+e.getMessage());}
                }
                BatchResult r=B.processAll(docs,4);
                System.out.printf("success=%d errors=%d logged=%d%n",r.successCount(),r.errors().size(),r.loggedErrorCount());
            }
            return;
        }
        Document d=doc("D1",120);
        check("record",d.id().equals("D1")&&d.sizeKb()==120&&d.type().equals("PDF"));
        check("checksum",P.process(d).checksum()==(long)d.id().hashCode()*31+120);
        check("negative",rejects(()->P.process(doc("X",-1))));
        BatchResult counter=new BatchResult();
        counter.registerSuccess();counter.registerSuccess();counter.registerSuccess();
        check("3 successes",counter.successCount()==3);
        counter.registerError("X","first");counter.registerError("Y","second");
        check("2 errors",counter.errors().size()==2);
        BatchResult concurrent=new BatchResult();
        ExecutorService pool=Executors.newFixedThreadPool(4);
        try{
            List<Future<?>> work=new ArrayList<>();
            for(int i=0;i<4;i++)work.add(pool.submit(concurrent::registerSuccess));
            for(Future<?> f:work) f.get();
        } finally {pool.shutdown();pool.awaitTermination(5,TimeUnit.SECONDS);}
        check("atomic four",concurrent.successCount()==4);
        B.processAll(List.of(d),0);check("pool 0 -> 1",B.effectivePoolSize()==1);
        B.processAll(List.of(d),20);check("pool 20 -> 8",B.effectivePoolSize()==8);
        BatchResult empty=B.processAll(List.of(),2);check("empty",empty.successCount()==0&&empty.errors().isEmpty());
        check("one doc",B.processAll(List.of(d),1).successCount()==1);
        check("four docs",B.processAll(many(4),2).successCount()==4);
        BatchResult mixed=B.processAll(List.of(d,doc("bad",-1),doc("ok",2)),2);
        check("isolated failure",mixed.successCount()==2&&mixed.errors().containsKey("bad"));
        check("shutdown",B.isShutdown());
        check("null id",B.processAll(List.of(doc(null,2)),2).errors().containsKey("<null>"));
        check("100 docs",B.processAll(many(100),8).successCount()==100);
        check("PDF",B.processAll(List.of(d),1).successCount()==1);
        check("UNKNOWN",B.processAll(List.of(new Document("U",5,"UNKNOWN")),1).successCount()==1);
        BatchResult repeat=B.processAll(List.of(d),2);check("repeat",repeat.successCount()==1&&repeat.errors().isEmpty());
        PrintStream original=System.err;
        ByteArrayOutputStream captured=new ByteArrayOutputStream();
        BatchResult good,bad;
        try(PrintStream capture=new PrintStream(captured,true,StandardCharsets.UTF_8)){
            System.setErr(capture);
            good=B.processAll(List.of(d),2);
            check("27A success no log",captured.size()==0);
            bad=B.processAll(List.of(doc("ERR1",-1),doc("ERR2",-5),d),3);
        } finally {System.setErr(original);}
        String log=captured.toString(StandardCharsets.UTF_8);
        System.err.print(log);
        check("27A logged both",log.contains("FAILED ERR1: size")&&log.contains("FAILED ERR2: size")&&bad.successCount()==1);
        check("27B count zero",addLoggedErrorCount(good)==0);
        check("27B count two",addLoggedErrorCount(bad)==2&&bad.errors().size()==2);
        System.out.println("Unit PASS: "+passed);
        List<Document> docs = new ArrayList<>();
        List<Boolean> expected = new ArrayList<>();
        List<String> rowNames = new ArrayList<>();
        int row = 0;
        for (String line : Files.readAllLines(Path.of("data/sample.csv"))) {
            if (line.startsWith("#") || line.startsWith("id;")) continue;
            String name = "data/" + (++row);
            String[] fields = line.split(";", -1);
            if (fields.length != 4) { check(name, false); continue; }
            boolean shouldSucceed = fields[3].equals("OK");
            try {
                Document document = parse(String.join(";", Arrays.copyOf(fields, 3)));
                docs.add(document);
                expected.add(shouldSucceed);
                rowNames.add(name);
            } catch (IllegalArgumentException ex) {
                check(name, !shouldSucceed);
            }
        }
        BatchResult csvResult = B.processAll(docs, 4);
        for (int i = 0; i < docs.size(); i++) {
            boolean ok = !csvResult.errors().containsKey(docs.get(i).id());
            check(rowNames.get(i), ok == expected.get(i));
        }
        System.out.println("CSV batch: success=" + csvResult.successCount() +
                " errors=" + csvResult.errors().size() + " logged=" + csvResult.loggedErrorCount());
        System.out.printf("PASS=%d FAIL=%d%n",passed,failed);
        if(failed>0)System.exit(1);
    }
}
