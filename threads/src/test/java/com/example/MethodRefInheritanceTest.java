package com.example;

import java.util.function.Supplier;

class Base implements Supplier<Integer>{

    @Override
    public Integer get() {
        return Integer.valueOf(1);
    }

    
}

class Derived extends Base {

    @Override
    public Integer get() {
        return Integer.valueOf(2);
    }   
}

final class MethodRef {
    private MethodRef() {}
    
    public static Integer get(final Supplier<Integer> sp) {
        return sp.get();
    }
}

public class MethodRefInheritanceTest {


    public void testBase() {
        final Base b = new Base();
        final Integer ret = MethodRef.get(b::get);
        assert ret.intValue() == 1;
    }

    public void testDerived() {
         final Base b = new Derived();
        final Integer ret = MethodRef.get(b::get);
        assert ret.intValue() == 2;
    }
}
