package pl.kolory;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import static org.lwjgl.opengl.GL32.*;

public class Effect {
    private static int program, vao, tex, texW, texH;

    private static final String VS = """
        #version 150
        out vec2 uv;
        void main() {
            uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
            gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
        }
        """;
    private static final String FS = """
        #version 150
        uniform sampler2D img;
        uniform vec4 s;
        in vec2 uv;
        out vec4 color;
        void main() {
            vec3 c = texture(img, uv).rgb;
            c = mix(vec3(dot(c, vec3(0.2126, 0.7152, 0.0722))), c, s.x);
            c *= s.y;
            c = (c - 0.5) * s.z + 0.5;
            float t = (s.w - 1.0) * 0.2;
            c *= vec3(1.0 + t, 1.0, 1.0 - t);
            color = vec4(clamp(c, 0.0, 1.0), 1.0);
        }
        """;

    private static int shader(int type, String src) {
        int id = glCreateShader(type);
        glShaderSource(id, src);
        glCompileShader(id);
        if (glGetShaderi(id, GL_COMPILE_STATUS) == 0) throw new IllegalStateException(glGetShaderInfoLog(id));
        return id;
    }

    public static void apply() {
        float[] v = Config.values;
        if (v[0] == 1f && v[1] == 1f && v[2] == 1f && v[3] == 1f) return;

        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        main.bindWrite(true);

        int oldProgram = glGetInteger(GL_CURRENT_PROGRAM);
        int oldVao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int oldUnit = glGetInteger(GL_ACTIVE_TEXTURE);
        glActiveTexture(GL_TEXTURE0);
        int oldTex = glGetInteger(GL_TEXTURE_BINDING_2D);
        boolean blend = glIsEnabled(GL_BLEND), depth = glIsEnabled(GL_DEPTH_TEST);
        boolean cull = glIsEnabled(GL_CULL_FACE), scissor = glIsEnabled(GL_SCISSOR_TEST);

        if (program == 0) {
            program = glCreateProgram();
            glAttachShader(program, shader(GL_VERTEX_SHADER, VS));
            glAttachShader(program, shader(GL_FRAGMENT_SHADER, FS));
            glLinkProgram(program);
            vao = glGenVertexArrays();
            tex = glGenTextures();
        }
        glBindTexture(GL_TEXTURE_2D, tex);
        if (texW != main.width || texH != main.height) {
            texW = main.width;
            texH = main.height;
            glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, texW, texH, 0, GL_RGBA, GL_UNSIGNED_BYTE, 0L);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
            glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        }
        glCopyTexSubImage2D(GL_TEXTURE_2D, 0, 0, 0, 0, 0, texW, texH);

        glDisable(GL_BLEND);
        glDisable(GL_DEPTH_TEST);
        glDisable(GL_CULL_FACE);
        glDisable(GL_SCISSOR_TEST);
        glUseProgram(program);
        glUniform1i(glGetUniformLocation(program, "img"), 0);
        glUniform4f(glGetUniformLocation(program, "s"), v[0], v[1], v[2], v[3]);
        glBindVertexArray(vao);
        glDrawArrays(GL_TRIANGLES, 0, 3);

        glBindVertexArray(oldVao);
        glUseProgram(oldProgram);
        glBindTexture(GL_TEXTURE_2D, oldTex);
        glActiveTexture(oldUnit);
        if (blend) glEnable(GL_BLEND);
        if (depth) glEnable(GL_DEPTH_TEST);
        if (cull) glEnable(GL_CULL_FACE);
        if (scissor) glEnable(GL_SCISSOR_TEST);
    }
}
