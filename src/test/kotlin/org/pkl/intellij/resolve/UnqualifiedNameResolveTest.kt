/**
 * Copyright © 2026 Apple Inc. and the Pkl project authors. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.pkl.intellij.resolve

import org.assertj.core.api.Assertions.assertThat
import org.pkl.intellij.PklFileType
import org.pkl.intellij.PklTestCase
import org.pkl.intellij.psi.PklClassMethod
import org.pkl.intellij.psi.PklClassProperty
import org.pkl.intellij.psi.PklObjectMethod
import org.pkl.intellij.psi.PklObjectProperty

/**
 * Tests that members of an object body are not in scope for "eager" expressions directly inside
 * that body: object entry keys, `for` generator iterables, and `when` generator conditions.
 */
class UnqualifiedNameResolveTest : PklTestCase() {
  private fun resolve(text: String) = run {
    myFixture.configureByText(PklFileType, text.trimIndent())
    myFixture.getReferenceAtCaretPosition()!!.resolve()
  }

  // region properties

  fun `test property - entry value sees enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = 1
          [0] = fo<caret>o
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectProperty::class.java)
  }

  fun `test property - entry key does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = 1
          [fo<caret>o] = 2
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test property - entry key resolves to outer scope, skipping enclosing object`() {
    val resolved =
      resolve(
        """
        foo = 0
        res {
          local foo = 1
          [fo<caret>o] = 2
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklClassProperty::class.java)
  }

  fun `test property - entry key in nested object sees its own enclosing members`() {
    val resolved =
      resolve(
        """
        res {
          [new Dynamic { local foo = 1; bar = fo<caret>o }] = 2
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectProperty::class.java)
  }

  fun `test property - for generator iterable does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = List(1)
          for (x in fo<caret>o) { x }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test property - for generator body sees enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = 1
          for (x in List(1)) { fo<caret>o }
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectProperty::class.java)
  }

  fun `test property - when generator condition does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = true
          when (fo<caret>o) { 1 }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test property - when generator body sees enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = true
          when (true) { fo<caret>o }
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectProperty::class.java)
  }

  fun `test property - spread does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local foo = List(1)
          ...fo<caret>o
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test property - spread resolves to outer scope, skipping enclosing object`() {
    val resolved =
      resolve(
        """
        foo = List(1)
        res {
          local foo = List(1)
          ...fo<caret>o
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklClassProperty::class.java)
  }

  fun `test property - spread in nested object sees its own enclosing members`() {
    val resolved =
      resolve(
        """
        res {
          ...new Listing { local foo = List(1); fo<caret>o }
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectProperty::class.java)
  }

  // endregion

  // region methods

  fun `test method - entry value sees enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = 1
          [0] = fo<caret>o()
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectMethod::class.java)
  }

  fun `test method - entry key does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = 1
          [fo<caret>o()] = 2
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test method - entry key resolves to outer scope, skipping enclosing object`() {
    val resolved =
      resolve(
        """
        function foo() = 0
        res {
          local function foo() = 1
          [fo<caret>o()] = 2
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklClassMethod::class.java)
  }

  fun `test method - entry key in nested object sees its own enclosing members`() {
    val resolved =
      resolve(
        """
        res {
          [new Dynamic { local function foo() = 1; bar = fo<caret>o() }] = 2
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectMethod::class.java)
  }

  fun `test method - for generator iterable does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = List(1)
          for (x in fo<caret>o()) { x }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test method - for generator body sees enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = 1
          for (x in List(1)) { fo<caret>o() }
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectMethod::class.java)
  }

  fun `test method - when generator condition does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = true
          when (fo<caret>o()) { 1 }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test method - when generator body sees enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = true
          when (true) { fo<caret>o() }
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectMethod::class.java)
  }

  fun `test method - spread does not see enclosing object member`() {
    val resolved =
      resolve(
        """
        res {
          local function foo() = List(1)
          ...fo<caret>o()
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test method - spread resolves to outer scope, skipping enclosing object`() {
    val resolved =
      resolve(
        """
        function foo() = List(1)
        res {
          local function foo() = List(1)
          ...fo<caret>o()
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklClassMethod::class.java)
  }

  fun `test method - spread in nested object sees its own enclosing members`() {
    val resolved =
      resolve(
        """
        res {
          ...new Listing { local function foo() = List(1); fo<caret>o() }
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklObjectMethod::class.java)
  }

  // endregion

  // region implicit this

  // Members of the amended type (here, `Listing`) are in scope of the object body,
  // but not of its eager expressions.

  fun `test implicit this property - entry value sees member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          [0] = le<caret>ngth
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklClassProperty::class.java)
  }

  fun `test implicit this property - entry key does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          [le<caret>ngth] = 0
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this property - for iterable does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          for (x in List(le<caret>ngth)) { x }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this property - when condition does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          when (le<caret>ngth == 0) { 1 }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this property - spread does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          ...List(le<caret>ngth)
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this property - eager expression resolves to member of outer this`() {
    val resolved =
      resolve(
        """
        length = 1
        res = new Listing<Int> {
          [le<caret>ngth] = 0
        }
        """
      )
    assertThat(resolved).isNotNull
    assertThat(resolved!!.containingFile).isEqualTo(myFixture.file)
  }

  fun `test implicit this method - entry value sees member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          [0] = to<caret>List().length
        }
        """
      )
    assertThat(resolved).isInstanceOf(PklClassMethod::class.java)
  }

  fun `test implicit this method - entry key does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          [to<caret>List().length] = 0
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this method - for iterable does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          for (x in to<caret>List()) { x }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this method - when condition does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          when (to<caret>List().isEmpty) { 1 }
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this method - spread does not see member of amended type`() {
    val resolved =
      resolve(
        """
        res = new Listing<Int> {
          ...to<caret>List()
        }
        """
      )
    assertThat(resolved).isNull()
  }

  fun `test implicit this method - eager expression resolves to member of outer this`() {
    val resolved =
      resolve(
        """
        function toList() = List(1)
        res = new Listing<Int> {
          [to<caret>List().length] = 0
        }
        """
      )
    assertThat(resolved).isNotNull
    assertThat(resolved!!.containingFile).isEqualTo(myFixture.file)
  }

  // endregion
}
