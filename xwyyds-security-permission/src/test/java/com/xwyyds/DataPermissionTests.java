package com.xwyyds;


import com.xwyyds.scope.support.MappedResourceProperties;
import com.xwyyds.scope.other.ResourceAttribute;
import com.xwyyds.scope.other.TypedValue;
import com.xwyyds.scope.support.AbstractScopeNode;
import com.xwyyds.scope.support.ReflectivePropertyAccessor;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class DataPermissionTests extends ScopeTests {

    static final Map<String, ResourceAttribute> map = new HashMap<>();

    static {
        map.put("id", new ResourceAttribute("id", Integer.class));
        map.put("name", new ResourceAttribute("name", String.class));
        map.put("age", new ResourceAttribute("age", Integer.class));
        map.put("email", new ResourceAttribute("name", String.class));
        map.put("phone", new ResourceAttribute("name", String.class));

    }

    String expr1 = "age > 10 and name = 'xwyyds' and email like 'xwyyds%'";
    String expr2 = "age > 20 and name = 'xwyyds' and email like 'xwyyds%'";

    @Test
    public void test() {
        AbstractScopeNode ast1 = ast(expr1, context(map));
        AbstractScopeNode ast2 = ast(expr2, context(map));
        assertThat(ast1.matches(new MappedResourceProperties("user", createUser()))).isTrue();
        assertThat(ast2.matches(new MappedResourceProperties("user", createUser()))).isFalse();
    }

    @Test
    void embed(){
        AbstractScopeNode ast1 = ast(embed1, context(embedMap));
        AbstractScopeNode ast2 = ast(embed2, context(embedMap));
        assertThat(ast1.matches(new MappedResourceProperties("user", createUser()))).isTrue();

    }

    @Test
    void testPropertyAccessor() {
        ReflectivePropertyAccessor accessor = new ReflectivePropertyAccessor();
        User user = createUser();
        boolean canRead = accessor.canRead(null, user, "name");
        assertThat(canRead).isTrue();
        TypedValue name = accessor.read(null, user, "name");
        assertThat(name.getValue()).isEqualTo("xwyyds");
    }


    private User createUser() {
        User user = new User();
        user.setId(1);
        user.setName("xwyyds");
        user.setAge(18);
        user.setEmail("xwyyds.com");
        user.setPhone("10086");

        Address address = new Address();
        address.setId(1);
        address.setCountry("中国");
        address.setProvince("浙江省");
        address.setDetails("慈溪");
        user.setAddress(address);

        Role role = new Role();
        role.setId(1);
        role.setName("admin");
        user.setRole(role);
        return user;
    }

    public class User {
        public int id;
        public String name;
        public int age;
        public String email;
        public String phone;
        public Address address;
        public Role role;

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public Address getAddress() {
            return address;
        }

        public void setAddress(Address address) {
            this.address = address;
        }

        public Role getRole() {
            return role;
        }

        public void setRole(Role role) {
            this.role = role;
        }
    }

    private class Role {
        long id;
        String name;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    private class Address {
        private long id;
        private String country;
        private String province;
        private String details;

        public long getId() {
            return id;
        }

        public void setId(long id) {
            this.id = id;
        }

        public String getCountry() {
            return country;
        }

        public void setCountry(String country) {
            this.country = country;
        }

        public String getProvince() {
            return province;
        }

        public void setProvince(String province) {
            this.province = province;
        }

        public String getDetails() {
            return details;
        }

        public void setDetails(String details) {
            this.details = details;
        }
    }
}
