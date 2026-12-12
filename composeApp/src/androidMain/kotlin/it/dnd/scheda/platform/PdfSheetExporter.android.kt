package it.dnd.scheda.platform

import android.content.Context
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDCheckBox
import com.tom_roush.pdfbox.pdmodel.interactive.form.PDTextField
import it.dnd.scheda.data.pdf.PdfSheetFieldMapper
import it.dnd.scheda.domain.model.CharacterSheet
import it.dnd.scheda.ui.i18n.AppStrings
import it.dnd.scheda.ui.i18n.StringsIt
import java.io.ByteArrayOutputStream

object PdfSheetExporter {
    fun generateCharacterPdf(
        context: Context,
        sheet: CharacterSheet,
        strings: AppStrings = StringsIt
    ): ByteArray {
        PDFBoxResourceLoader.init(context.applicationContext)

        val formValues = PdfSheetFieldMapper.map(sheet, strings)

        context.assets.open("5E_CharacterSheet_Fillable.pdf").use { inputStream ->
            PDDocument.load(inputStream).use { document ->
                val acroForm = document.documentCatalog.acroForm

                formValues.textFields.forEach { (fieldName, value) ->
                    (acroForm.getField(fieldName) as? PDTextField)?.value = value
                }
                formValues.checkBoxes.forEach { (fieldName, checked) ->
                    (acroForm.getField(fieldName) as? PDCheckBox)?.apply {
                        if (checked) check() else unCheck()
                    }
                }

                acroForm.refreshAppearances()

                val out = ByteArrayOutputStream()
                document.save(out)
                return out.toByteArray()
            }
        }
    }
}
