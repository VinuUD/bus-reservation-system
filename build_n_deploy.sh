mvn -q -e clean package
# Remove existing bus-reservation wars
rm -rf $(brew --prefix tomcat@10)/libexec/webapps/bus-reservation*
# copy to Tomcat webapps (adjust path to your Tomcat)
cp target/bus-reservation.war $(brew --prefix tomcat@10)/libexec/webapps/
# start Tomcat
$(brew --prefix tomcat@10)/bin/catalina run