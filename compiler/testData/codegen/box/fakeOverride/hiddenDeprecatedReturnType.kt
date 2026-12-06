// TARGET_BACKEND: JVM
// WITH_STDLIB

open class Base {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): Int = 1
    open fun foo(): Long = 2
}

// Overrides only foo(): Long, hidden foo(): Int is inherited
open class Derived : Base() {
    override fun foo(): Long = 3
}

// Overrides only foo(): Int, foo(): Long is inherited
class DerivedOld : Base() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 3
}

// Derived inherits hidden foo(): Int, so it can be overridden here
class SubOfDerived : Derived() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Int = 4
}

open class BaseGeneric<T>(val t: T) {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    open fun foo(): T = t
    open fun foo(): List<T> = listOf(t)
}

// Overrides only foo(): List<T>
class DerivedGeneric : BaseGeneric<String>("a") {
    override fun foo(): List<String> = listOf("b")
}

interface A4 {
    fun foo(): Int
}
interface B4 {
    fun foo(): Long
}

// Hidden overload set in the declaring class: each foo overrides only its exact match
class Impl : A4, B4 {
    override fun foo(): Int = 1
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    override fun foo(): Long = 2
}

interface Unrelated {
    fun foo(x: Int) {}
}

// Several supertypes: Base's foo(): Int and foo(): Long must not be merged
class DerivedWithUnrelated : Base(), Unrelated {
    override fun foo(): Long = 3
}

// Several supertypes, no override: both Base's foos are inherited separately
class NoOverride : Base(), Unrelated

interface OtherLong {
    fun foo(): Long
}

// foo(): Long of Base and OtherLong is a regular intersection, Base's hidden foo(): Int stays separate
abstract class AbstractMixed : Base(), OtherLong
class Mixed : AbstractMixed()

// Overrides Base.foo(): Long and OtherLong.foo(), hidden foo(): Int is inherited
class MixedOverride : Base(), OtherLong {
    override fun foo(): Long = 5
}

// Calls the JVM method foo with the given return type, works for hidden members too
fun Any.callFoo(returnType: Class<*>): Any? =
    javaClass.methods.single { it.name == "foo" && it.parameterTypes.isEmpty() && it.returnType == returnType }.invoke(this)

fun box(): String {
    val int = Int::class.javaPrimitiveType!!
    val long = Long::class.javaPrimitiveType!!

    if (Derived().callFoo(int) != 1) return "Fail Derived.foo(): Int"
    if (Derived().callFoo(long) != 3L) return "Fail Derived.foo(): Long"
    if ((Derived() as Base).foo() != 3L) return "Fail Derived.foo() via Base"

    if (DerivedOld().callFoo(int) != 3) return "Fail DerivedOld.foo(): Int"
    if (DerivedOld().callFoo(long) != 2L) return "Fail DerivedOld.foo(): Long"

    if (SubOfDerived().callFoo(int) != 4) return "Fail SubOfDerived.foo(): Int"
    if (SubOfDerived().callFoo(long) != 3L) return "Fail SubOfDerived.foo(): Long"

    if (DerivedGeneric().callFoo(Any::class.java) != "a") return "Fail DerivedGeneric.foo(): T"
    if (DerivedGeneric().callFoo(List::class.java) != listOf("b")) return "Fail DerivedGeneric.foo(): List<T>"

    if ((Impl() as A4).foo() != 1) return "Fail Impl.foo() via A4"
    if ((Impl() as B4).foo() != 2L) return "Fail Impl.foo() via B4"

    if (DerivedWithUnrelated().callFoo(int) != 1) return "Fail DerivedWithUnrelated.foo(): Int"
    if (DerivedWithUnrelated().callFoo(long) != 3L) return "Fail DerivedWithUnrelated.foo(): Long"

    if (NoOverride().callFoo(int) != 1) return "Fail NoOverride.foo(): Int"
    if (NoOverride().callFoo(long) != 2L) return "Fail NoOverride.foo(): Long"

    if (Mixed().callFoo(int) != 1) return "Fail Mixed.foo(): Int"
    if ((Mixed() as OtherLong).foo() != 2L) return "Fail Mixed.foo() via OtherLong"

    if (MixedOverride().callFoo(int) != 1) return "Fail MixedOverride.foo(): Int"
    if ((MixedOverride() as OtherLong).foo() != 5L) return "Fail MixedOverride.foo() via OtherLong"
    if ((MixedOverride() as Base).foo() != 5L) return "Fail MixedOverride.foo() via Base"

    return "OK"
}
