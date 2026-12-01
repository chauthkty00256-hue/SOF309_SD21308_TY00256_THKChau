package org.example.mock;

import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.WebResourceRoot;
import org.apache.catalina.connector.Connector;
import org.apache.catalina.loader.WebappLoader;
import org.apache.catalina.startup.Tomcat;
import org.apache.catalina.webresources.DirResourceSet;
import org.apache.catalina.webresources.StandardRoot;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Trình khởi chạy Tomcat 10.1 nhúng cục bộ ở chế độ giả lập (không cần SQL Server).
 * Hỗ trợ chạy trực tiếp qua main() hoặc nhúng vào bộ kiểm thử Selenium/TestNG E2E.
 */
public class LocalServerLauncher {

    public static Tomcat start(int port) throws Exception {
        System.setProperty("vsport.mock.mode", "true");

        Path webappDir = Paths.get("src", "main", "webapp").toAbsolutePath();
        Path classesDir = Paths.get("target", "classes").toAbsolutePath();
        Path workDir = Paths.get("target", "tomcat-work-" + port).toAbsolutePath();
        Files.createDirectories(workDir);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(workDir.toString());
        tomcat.setPort(port);

        Connector connector = new Connector("HTTP/1.1");
        connector.setPort(port);
        connector.setURIEncoding("UTF-8");
        tomcat.setConnector(connector);

        Context ctx = tomcat.addWebapp("", webappDir.toString());
        ctx.setReloadable(false);

        // Dùng parent-first delegation để tránh lỗi ClassCastException giữa app classloader
        // và ParallelWebappClassLoader khi Hibernate/JPA load Entity (vd: org.example.model.TaiKhoan).
        ctx.setParentClassLoader(LocalServerLauncher.class.getClassLoader());
        WebappLoader webappLoader = new WebappLoader();
        webappLoader.setDelegate(true);
        ctx.setLoader(webappLoader);

        WebResourceRoot resources = new StandardRoot(ctx);
        resources.addPreResources(new DirResourceSet(
                resources, "/WEB-INF/classes", classesDir.toString(), "/"));
        ctx.setResources(resources);

        File tempDir = workDir.resolve("tmp").toFile();
        tempDir.mkdirs();

        tomcat.start();
        return tomcat;
    }

    public static void stop(Tomcat tomcat) {
        if (tomcat == null) {
            return;
        }
        try {
            tomcat.stop();
        } catch (LifecycleException ignored) {
        }
        try {
            tomcat.destroy();
        } catch (LifecycleException ignored) {
        }
    }

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("server.port", "8080"));
        Tomcat tomcat = start(port);

        System.out.println("============================================================");
        System.out.println("  V-SPORT Local Mock Server đã khởi động thành công!");
        System.out.println("  URL: http://localhost:" + port + "/");
        System.out.println("  File JSON dữ liệu mẫu: " + MockConfig.getMockDataFilePath());
        System.out.println("  Tài khoản demo (mật khẩu chung: 123456):");
        System.out.println("    - Customer : khach1   (khach1@vsport.vn)");
        System.out.println("    - Manager  : manager1 (manager1@vsport.vn)");
        System.out.println("    - Staff    : staff1   (staff1@vsport.vn)");
        System.out.println("    - Admin    : admin    (admin@vsport.vn)");
        System.out.println("============================================================");

        tomcat.getServer().await();
    }
}
