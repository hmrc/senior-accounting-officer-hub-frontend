/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.auth

import base.SpecBase
import org.jsoup.Jsoup
import org.scalatest.wordspec.AnyWordSpec
import play.api.http.Status
import play.api.i18n.{Messages, MessagesApi}
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import views.html.auth.SignedOutView

class SignedOutControllerSpec extends SpecBase {

  private val fakeRequest = FakeRequest("GET", "/")

  private val controller = app.injector.instanceOf[SignedOutController]
  private val view       = app.injector.instanceOf[SignedOutView]

  private def messages: Messages = app.injector.instanceOf[MessagesApi].preferred(FakeRequest())

  "Signed out Controller" must {
    "return 200" in {
      val result = controller.onPageLoad()(fakeRequest)
      status(result) mustBe Status.OK
    }

    "render signed-out content and a sign-in link" in {
      val result = controller.onPageLoad()(fakeRequest)
      val doc    = Jsoup.parse(contentAsString(result))

      doc.title() must include("You have signed out")
      doc.select("h1").text() mustBe "You have signed out"
      doc.select("main").text() must include("You can sign in again to use this service.")
      val signIn = doc.select("a.govuk-button")
      signIn.text() mustBe "Sign in"
      signIn.attr("href") mustBe controllers.routes.IndexController.onPageLoad().url
    }

    "return HTML" in {
      val result = controller.onPageLoad()(fakeRequest)
      contentType(result) mustBe Some("text/html")
      charset(result) mustBe Some("utf-8")
      contentAsString(result) mustBe view()(fakeRequest, messages).toString
    }
  }
}
