package com.xwyyds;

import com.xwyyds.annotation.PermissionAccessControl;
import com.xwyyds.annotation.RoledAccessControl;

import static org.assertj.core.api.Assertions.assertThat;

public class AccessControlTest {


    @RoledAccessControl("USER")
    interface A {
        void hello();
    }


    interface B {

        @RoledAccessControl("USER")
        void hello();
    }

    @RoledAccessControl("ADMIN")
    interface C {

        @RoledAccessControl("USER")
//选择方法上的
        void hello();
    }


    @RoledAccessControl("XXX")
    static class Class1 implements C {

        @Override
        public void hello() {//选择当前类上的@RoledAccessControl("XXX")
            System.out.println("hello");
        }
    }

    static class Class2 implements C {

        @RoledAccessControl("XXXX")
        @Override
        public void hello() {//选择当前方法上的
            System.out.println("hello");
        }
    }

    @RoledAccessControl("XXX")
    static class Class3 implements C {

        @RoledAccessControl("XXXX")
        @Override
        public void hello() {//选择当前方法上的
            System.out.println("hello");
        }
    }

    @PermissionAccessControl("XXX")
    static class Class {

        @RoledAccessControl("XXXX")
        public void hello() {
            System.out.println("hello");
        }
    }

}
