plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "1.7.20"
}

group = "org.qiuhua.qrolesystem"
version = "1.0-SNAPSHOT"

repositories {
    mavenLocal()  //加载本地仓库
    mavenCentral()  //加载中央仓库
    maven {
        name = "spigotmc-repo"
        url = uri ("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
    }  //SpigotMC仓库

    maven {
        name = "minecraft-repo"
        url = uri ("https://libraries.minecraft.net/")
        // this lets gradle know where to look for authlib
    }

    maven {
        name = "arcartx-repo"
        url = uri ("https://seventeen-artist-maven.pkg.coding.net/repository/arcartx/public/")
    }
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.20.1-R0.1-SNAPSHOT")  //仅在编译时可用
    compileOnly("com.mojang:authlib:1.5.20")  //仅在编译时可用
    compileOnly(fileTree("src/libs"))
    compileOnly("com.google.code.gson:gson:2.10.1")
    compileOnly("com.zaxxer:HikariCP:4.0.3")//数据库连接池
    compileOnly ("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")
    compileOnly("priv.seventeen.artist.arcartx:ArcartX:1.6.581.20:api")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<Jar>().configureEach {
    archiveFileName.set("[R][角色系统]QRoleSystem-1.0.0.jar")
    destinationDirectory.set(File ("D:\\我的世界插件"))
}

tasks.withType<JavaCompile>{
    options.encoding = "UTF-8"
}