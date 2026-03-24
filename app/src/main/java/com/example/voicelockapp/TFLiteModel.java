package com.example.voicelockapp;

import android.content.Context;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.common.FileUtil;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

public class TFLiteModel {

    private Interpreter interpreter;
    private int inputSize;
    private int embeddingSize;

    public TFLiteModel(Context ctx, String modelName) throws IOException {
        ByteBuffer modelBuffer = FileUtil.loadMappedFile(ctx, modelName);
        Interpreter.Options options = new Interpreter.Options();
        options.setNumThreads(4);
        interpreter = new Interpreter(modelBuffer, options);

        int[] inputShape = interpreter.getInputTensor(0).shape();   // [1, N]
        int[] outputShape = interpreter.getOutputTensor(0).shape(); // [1, EMB]
        inputSize = inputShape[1];
        embeddingSize = outputShape[1];
    }

    private ByteBuffer convertAudioToByteBuffer(float[] audio) {
        ByteBuffer bb = ByteBuffer.allocateDirect(inputSize * 4);
        bb.order(ByteOrder.nativeOrder());

        float[] data = new float[inputSize];
        Arrays.fill(data, 0f);

        int len = Math.min(audio.length, inputSize);
        System.arraycopy(audio, 0, data, 0, len);

        bb.asFloatBuffer().put(data);
        return bb;
    }

    public float[] getEmbedding(float[] audio) {
        ByteBuffer input = convertAudioToByteBuffer(audio);
        TensorBuffer output = TensorBuffer.createFixedSize(
                new int[]{1, embeddingSize},
                org.tensorflow.lite.DataType.FLOAT32
        );
        interpreter.run(input, output.getBuffer());
        return output.getFloatArray();
    }

    public int getInputSize() { return inputSize; }

    public void close() {
        if (interpreter != null) interpreter.close();
    }
}
