package it.dnd.scheda.platform

import it.dnd.scheda.data.pdf.PdfSheetFieldMapper
import it.dnd.scheda.domain.model.CharacterSheet
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.interactive.form.PDCheckBox
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField
import java.io.ByteArrayOutputStream

object PdfSheetExporter {
    fun generateCharacterPdf(sheet: CharacterSheet): ByteArray {
        val stream = PdfSheetExporter::class.java.getResourceAsStream("/5E_CharacterSheet_Fillable.pdf")
            ?: error("Template PDF non trovato nelle risorse")

        val formValues = PdfSheetFieldMapper.map(sheet)

        stream.use { inputStream ->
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
