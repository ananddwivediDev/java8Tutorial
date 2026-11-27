package com.interview.designpatterns;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static com.interview.util.Printer.*;

/**
 * Structural patterns: Adapter, Decorator, Proxy (static + JDK dynamic proxy), Facade.
 */
public class StructuralPatterns {

    // ---------- Adapter ----------
    interface PaymentGateway { String pay(double amountInRupees); }

    static class LegacyDollarApi {                       // incompatible existing class
        String makePayment(double dollars) { return "Paid $" + String.format("%.2f", dollars); }
    }

    static class DollarAdapter implements PaymentGateway {
        private final LegacyDollarApi legacy = new LegacyDollarApi();
        public String pay(double rupees) { return legacy.makePayment(rupees / 83.0); }
    }

    // ---------- Decorator ----------
    interface Coffee { double cost(); String desc(); }

    static class SimpleCoffee implements Coffee {
        public double cost() { return 100; }
        public String desc() { return "Coffee"; }
    }

    static abstract class CoffeeDecorator implements Coffee {
        protected final Coffee inner;
        CoffeeDecorator(Coffee inner) { this.inner = inner; }
    }

    static class Milk extends CoffeeDecorator {
        Milk(Coffee c) { super(c); }
        public double cost() { return inner.cost() + 20; }
        public String desc() { return inner.desc() + " + Milk"; }
    }

    static class Caramel extends CoffeeDecorator {
        Caramel(Coffee c) { super(c); }
        public double cost() { return inner.cost() + 35; }
        public String desc() { return inner.desc() + " + Caramel"; }
    }

    // ---------- Proxy ----------
    interface ImageService { String load(String name); }

    static class RealImageService implements ImageService {
        public String load(String name) { sleep(30); return "image:" + name; }
    }

    static class CachingProxy implements ImageService {   // static proxy adding caching
        private final ImageService real = new RealImageService();
        private final Map<String, String> cache = new HashMap<>();
        public String load(String name) { return cache.computeIfAbsent(name, real::load); }
    }

    // ---------- Facade ----------
    static class Inventory { boolean reserve(String item) { return true; } }
    static class Billing { String charge(double amt) { return "charged " + amt; } }
    static class Shipping { String ship(String item) { return "shipped " + item; } }

    static class OrderFacade {                            // one simple entry point to a subsystem
        private final Inventory inventory = new Inventory();
        private final Billing billing = new Billing();
        private final Shipping shipping = new Shipping();

        String placeOrder(String item, double amount) {
            if (!inventory.reserve(item)) return "out of stock";
            return billing.charge(amount) + ", " + shipping.ship(item);
        }
    }

    public static void main(String[] args) {
        title("Structural Patterns: Adapter, Decorator, Proxy, Facade");

        section("Adapter");
        PaymentGateway gw = new DollarAdapter();
        line(gw.pay(8300));

        section("Decorator");
        Coffee order = new Caramel(new Milk(new SimpleCoffee()));
        line(order.desc() + " = " + order.cost());

        section("Proxy (caching)");
        ImageService proxy = new CachingProxy();
        long t = System.currentTimeMillis();
        proxy.load("logo.png");
        long first = System.currentTimeMillis() - t;
        t = System.currentTimeMillis();
        proxy.load("logo.png");
        long second = System.currentTimeMillis() - t;
        show("first / cached call ms", first + " / " + second);

        section("JDK dynamic proxy (how Spring AOP works for interfaces)");
        ImageService real = new RealImageService();
        ImageService logging = (ImageService) Proxy.newProxyInstance(
                ImageService.class.getClassLoader(), new Class<?>[]{ImageService.class},
                (p, method, margs) -> {
                    line("before " + method.getName() + "(" + margs[0] + ")");
                    Object result = method.invoke(real, margs);
                    line("after  " + method.getName() + " -> " + result);
                    return result;
                });
        logging.load("banner.jpg");

        section("Facade");
        line(new OrderFacade().placeOrder("Laptop", 75_000));

        section("Interview questions");
        qa("Decorator vs Inheritance?",
                "Decorator adds behaviour at RUNTIME by wrapping, and combinations don't need a subclass each\n"
                        + "(Milk+Caramel). JDK: BufferedReader(new FileReader()), Collections.synchronizedList.");
        qa("Adapter vs Decorator vs Proxy?",
                "Adapter: changes the interface to make incompatible classes work together (Arrays.asList, InputStreamReader).\n"
                        + "Decorator: same interface, adds responsibilities.\n"
                        + "Proxy: same interface, controls access (lazy load, caching, security, remote, AOP).");
        qa("What is a dynamic proxy?",
                "A proxy class generated at runtime (java.lang.reflect.Proxy for interfaces, CGLIB/ByteBuddy for classes)\n"
                        + "routing calls to an InvocationHandler - basis of Spring AOP, @Transactional, Hibernate lazy loading.");
        qa("What is a Facade?", "A simplified interface to a complex subsystem (e.g. a service layer, SLF4J).");
    }
}
