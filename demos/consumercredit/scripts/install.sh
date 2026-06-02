mvn install:install-file -DgroupId=javax.ejb -DartifactId=ejb \
          -Dversion=2.1 -Dpackaging=jar -Dfile=libs/ejb-2_1-api.jar
mvn install:install-file -DgroupId=javax.ejb -DartifactId=ejb \
          -Dversion=3.0 -Dpackaging=jar -Dfile=libs/ejb-3_0-api.jar